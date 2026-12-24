package com.vatoo.erick.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LearnedWordsTest {

    private val english = KeyboardLanguage.ENGLISH
    private val spanish = KeyboardLanguage.SPANISH

    // The text that ERICK stored before this screen existed
    private val storedEnglish =
        "[meta]\nversion\t2\n[words]\nerick\t7\t1\nhello\t3\t0\nworld\t2\t0\n" +
            "[bigrams]\nerick\thello\t1\nhello\terick\t4\nhello\tworld\t2\n"
    private val storedSpanish = "[meta]\nversion\t2\n[words]\nhello\t1\t1\nhola\t5\t0\n[bigrams]\nhola\thello\t2\n"
    private val stored = PredictionProfileBundle.serialize(mapOf(english to storedEnglish, spanish to storedSpanish))

    @Test
    fun wordsAreListedInAlphabeticalOrderWithTheirCounts() {
        val text = PredictionProfileBundle.serialize(mapOf(english to "[words]\nzebra\t2\t0\napple\t9\t1\n[bigrams]\n"))

        assertEquals(
            listOf(LearnedWord("apple", 9, added = true), LearnedWord("zebra", 2, added = false)),
            LearnedWords.words(text, english)
        )
    }

    @Test
    fun aLanguageWithoutLearnedWordsHasAnEmptyList() {
        assertTrue(LearnedWords.words("", english).isEmpty())
        assertTrue(LearnedWords.words(stored, KeyboardLanguage.GERMAN).isEmpty())
    }

    @Test
    fun searchIgnoresUpperAndLowerCaseAndSpacesAround() {
        val words = LearnedWords.words(stored, english)

        assertEquals(listOf("hello", "world"), LearnedWords.search(words, "LO").map { it.word } + LearnedWords.search(words, " wor ").map { it.word })
        assertEquals(words, LearnedWords.search(words, "  "))
        assertTrue(LearnedWords.search(words, "xyz").isEmpty())
    }

    @Test
    fun searchFindsAWordWithACurlyApostrophe() {
        val words = LearnedWords.words(LearnedWords.addWord("", english, "don't"), english)

        assertEquals(words, LearnedWords.search(words, "Don\u2019t"))
    }

    @Test
    fun addedWordIsNormalizedAndGetsACountOfOne() {
        val text = LearnedWords.addWord(stored, english, " Zo\u00eb. ")

        assertEquals(LearnedWord("zo\u00eb", 1, added = true), LearnedWords.words(text, english).last())
    }

    @Test
    fun addingAKnownWordSetsTheFlagAndKeepsTheCount() {
        val text = LearnedWords.addWord(stored, english, "Hello")

        assertEquals(LearnedWord("hello", 3, added = true), LearnedWords.words(text, english)[1])
        assertEquals(3, LearnedWords.words(text, english).size)
    }

    @Test
    fun textThatIsNotOneWordCannotBeAdded() {
        assertTrue(LearnedWords.canAdd("hello"))
        for (text in listOf("", "two words", "well-known", "...")) {
            assertFalse(LearnedWords.canAdd(text))
            assertEquals(stored, LearnedWords.addWord(stored, english, text))
        }
    }

    @Test
    fun addedWordIsSuggested() {
        val text = LearnedWords.addWord("", english, "Erickson")

        assertEquals("erickson", engineFrom(text).getSuggestions("eri").first())
    }

    @Test
    fun deletedWordLeavesEveryWordPair() {
        val text = LearnedWords.deleteWord(stored, english, "erick")

        assertEquals(
            "[meta]\nversion\t2\n[words]\nhello\t3\t0\nworld\t2\t0\n[bigrams]\nhello\tworld\t2\n",
            PredictionProfileBundle.deserialize(text)[english]
        )
    }

    @Test
    fun deletedDictionaryWordIsStillSuggested() {
        val text = LearnedWords.deleteWord(stored, english, "hello")

        assertTrue("hello" in engineFrom(text).getSuggestions("hell"))
    }

    @Test
    fun clearRemovesTheWordsAndThePairs() {
        val text = LearnedWords.clearWords(stored, english)

        assertTrue(LearnedWords.words(text, english).isEmpty())
        assertFalse(engineFrom(text).exportLearnedProfile().contains("hello"))
    }

    @Test
    fun aChangeInOneLanguageKeepsTheOther() {
        val changes = listOf(
            LearnedWords.addWord(stored, english, "new"),
            LearnedWords.deleteWord(stored, english, "hello"),
            LearnedWords.clearWords(stored, english),
            LearnedWords.merge(stored, read(LearnedWords.exportFile(stored, english)))
        )

        for (text in changes) {
            assertEquals(storedSpanish, PredictionProfileBundle.deserialize(text)[spanish])
        }
    }

    @Test
    fun profileFromBeforeTheBundleCanBeChanged() {
        val text = LearnedWords.deleteWord(storedEnglish, english, "erick")

        assertEquals(listOf("hello", "world"), LearnedWords.words(text, english).map { it.word })
    }

    @Test
    fun theStoredTextStaysTheSame() {
        val engine = WordPredictionEngine()
        engine.importLearnedProfile(storedEnglish)

        assertEquals(storedEnglish, engine.exportLearnedProfile())
    }

    @Test
    fun exportedFileHasOneEntryOnEachLine() {
        assertEquals(
            """
            {
              "format": "erick-learned-words",
              "version": 1,
              "language": "SPANISH",
              "words": [
                {"word": "hello", "count": 1, "added": true},
                {"word": "hola", "count": 5, "added": false}
              ],
              "pairs": [
                {"first": "hola", "second": "hello", "count": 2}
              ]
            }

            """.trimIndent(),
            LearnedWords.exportFile(stored, spanish)
        )
        assertEquals("erick-learned-words-norwegian-bokmal.json", LearnedWords.fileName(KeyboardLanguage.NORWEGIAN_BOKMAL))
    }

    @Test
    fun exportAndImportIntoAnEmptyProfileGiveTheSameProfile() {
        val file = read(LearnedWords.exportFile(stored, english))
        val text = LearnedWords.merge("", file)

        assertEquals(english, file.language)
        assertEquals(6, file.mergedCount)
        assertEquals(0, file.skippedCount)
        assertEquals(storedEnglish, PredictionProfileBundle.deserialize(text)[english])
    }

    @Test
    fun anEmptyProfileCanBeExportedAndImported() {
        val file = read(LearnedWords.exportFile("", english))

        assertEquals(0, file.mergedCount)
        assertEquals(LearnedWords.words(stored, english), LearnedWords.words(LearnedWords.merge(stored, file), english))
    }

    @Test
    fun mergeKeepsTheHigherCountAndTheAddedFlag() {
        val file = read(
            file(
                words = """{"word":"erick","count":2,"added":false},{"word":"hello","count":9,"added":true},{"word":"new","count":4},{"word":"world","count":1}""",
                pairs = """{"first":"hello","second":"world","count":8},{"first":"hello","second":"erick","count":1},{"first":"new","second":"world","count":3}"""
            )
        )

        assertEquals(
            "[meta]\nversion\t2\n[words]\nerick\t7\t1\nhello\t9\t1\nnew\t4\t0\nworld\t2\t0\n" +
                "[bigrams]\nerick\thello\t1\nhello\terick\t4\nhello\tworld\t8\nnew\tworld\t3\n",
            PredictionProfileBundle.deserialize(LearnedWords.merge(stored, file))[english]
        )
    }

    @Test
    fun importGoesToTheLanguageOfTheFile() {
        val text = LearnedWords.merge(stored, read(file(words = """{"word":"gato","count":1}""", language = "SPANISH")))

        assertEquals(listOf("gato", "hello", "hola"), LearnedWords.words(text, spanish).map { it.word })
        assertEquals(storedEnglish, PredictionProfileBundle.deserialize(text)[english])
    }

    @Test
    fun importNormalizesWordsAndJoinsTheSameWord() {
        val file = read(
            file(
                words = """{"word":" Don\u2019t ","count":2},{"word":"DON'T","count":5},{"word":"I","count":1}""",
                pairs = """{"first":"I","second":"Don't","count":3}"""
            )
        )

        assertEquals(listOf(LearnedWord("don't", 5, added = false), LearnedWord("i", 1, added = false)), LearnedWords.words(LearnedWords.merge("", file), english))
        assertTrue(LearnedWords.merge("", file).contains("i\\tdon't\\t3"))
    }

    @Test
    fun importSkipsEntriesThatAreNotValid() {
        val file = read(
            file(
                words = """{"word":"good","count":1},"text",7,null,{},{"word":"two words","count":1},{"word":"zero","count":0},""" +
                    """{"word":"minus","count":-4},{"word":"half","count":1.5},{"word":"text","count":"3"},{"word":"none"},""" +
                    """{"word":5,"count":1},{"word":"flag","count":1,"added":"yes"}""",
                pairs = """{"first":"good","count":1},{"first":"good","second":"well-known","count":1},{"first":"good","second":"good","count":2}"""
            )
        )

        assertEquals(2, file.mergedCount)
        assertEquals(14, file.skippedCount)
        assertEquals(listOf("good"), LearnedWords.words(LearnedWords.merge("", file), english).map { it.word })
    }

    @Test
    fun importSkipsAPairWithAWordThatTheFileDoesNotList() {
        val file = read(
            file(
                words = """{"word":"good","count":1},{"word":"luck","count":0}""",
                pairs = """{"first":"good","second":"hello","count":2},{"first":"hello","second":"good","count":2},""" +
                    """{"first":"good","second":"luck","count":2}"""
            )
        )

        assertEquals(1, file.mergedCount)
        assertEquals(4, file.skippedCount)
        assertFalse(LearnedWords.merge("", file).contains("hello"))
        assertFalse(LearnedWords.merge("", file).contains("luck"))
    }

    @Test
    fun aWordCanHave64Characters() {
        val longest = "a".repeat(64)
        assertTrue(LearnedWords.canAdd("$longest."))
        assertFalse(LearnedWords.canAdd(longest + "a"))
        assertEquals(stored, LearnedWords.addWord(stored, english, longest + "a"))

        val file = read(file(words = """{"word":"$longest","count":1},{"word":"${"a".repeat(100_000)}","count":1}"""))
        assertEquals(1, file.skippedCount)
        assertEquals(listOf(longest), LearnedWords.words(LearnedWords.merge("", file), english).map { it.word })
    }

    @Test
    fun importLimitsACount() {
        val file = read(file(words = """{"word":"many","count":1000001},{"word":"more","count":99999999999999},{"word":"limit","count":1000000}"""))

        assertEquals(listOf(1_000_000, 1_000_000, 1_000_000), LearnedWords.words(LearnedWords.merge("", file), english).map { it.count })
    }

    @Test
    fun aFileThatAUserEditedCanBeImported() {
        val edited = "\uFEFF\r\n { \"note\" : {\"by\": [\"me\", {\"x\": \"}\"}]}, \"words\":[\r\n\t{ \"added\" :true , \"extra\":null,\r\n" +
            "\"count\": 3 , \"word\":\"ni\\u00F1o\" } ] ,\"language\":\"SPANISH\", \"version\" : 1, \"format\":\"erick-learned-words\" }\n\n"

        val file = read(edited)

        assertEquals(1, file.mergedCount)
        assertEquals(listOf(LearnedWord("ni\u00f1o", 3, added = true)), LearnedWords.words(LearnedWords.merge("", file), spanish))
    }

    @Test
    fun brokenJsonIsRefused() {
        val good = LearnedWords.exportFile(stored, english)
        val broken = listOf(
            "", "   ", "hello", good.dropLast(3), good.take(good.length / 2), "$good}",
            good.replace("\"hello\", \"count\"", "\"hello, \"count\""),
            good.replaceFirst("},", "}"),
            good.replaceFirst("},", "},,"),
            good.replaceFirst("true", "yes"),
            good.replaceFirst("\"version\": 1", "\"version\" 1"),
            good.replaceFirst("\"word\"", "word"),
            good.replaceFirst("\"hello\"", "\"hel\nlo\""),
            good.replaceFirst("\"hello\"", "\"hel\\u12\""),
            good.replaceFirst("\"hello\"", "\"hel\\qlo\""),
            good.replace("\n  ]", ",\n  ]"),
            // Deep nesting must not use up the stack
            "[".repeat(200_000), "[".repeat(200_000) + "]".repeat(200_000)
        )

        for (text in broken) {
            assertEquals(LearnedWordsFileProblem.BROKEN, problem(text), text.take(300))
        }
    }

    @Test
    fun aFileWithAnotherFormatIsRefused() {
        for (text in listOf(
            "[]", "{}", "7",
            """{"format":"other","version":1,"language":"ENGLISH","words":[]}""",
            """{"format":"erick-learned-words","language":"ENGLISH","words":[]}""",
            """{"format":"erick-learned-words","version":"1","language":"ENGLISH","words":[]}""",
            """{"format":"erick-learned-words","version":0,"language":"ENGLISH","words":[]}""",
            """{"format":"erick-learned-words","version":1,"language":"ENGLISH","words":{"word":"hello"}}"""
        )) {
            assertEquals(LearnedWordsFileProblem.WRONG_FORMAT, problem(text), text)
        }
    }

    @Test
    fun aNewerVersionIsRefused() {
        assertEquals(LearnedWordsFileProblem.NEWER_VERSION, problem(file().replace("\"version\":1", "\"version\":2")))
        // Also when its content has another shape
        assertEquals(
            LearnedWordsFileProblem.NEWER_VERSION,
            problem("""{"format":"erick-learned-words","version":2,"words":{"hello":1},"pairs":null}""")
        )
    }

    @Test
    fun anUnknownLanguageIsRefused() {
        assertEquals(LearnedWordsFileProblem.UNKNOWN_LANGUAGE, problem(file(language = "KLINGON")))
        assertEquals(LearnedWordsFileProblem.UNKNOWN_LANGUAGE, problem(file().replace("\"language\":\"ENGLISH\",", "")))
    }

    private fun engineFrom(text: String) = WordPredictionEngine.createWithDefaultDictionary().apply {
        importLearnedProfile(PredictionProfileBundle.deserialize(text)[english].orEmpty())
    }

    private fun file(words: String = "", pairs: String = "", language: String = "ENGLISH") =
        """{"format":"erick-learned-words","version":1,"language":"$language","words":[$words],"pairs":[$pairs]}"""

    private fun read(text: String) = LearnedWords.readFile(text) as LearnedWordsFile.Read

    private fun problem(text: String) = (LearnedWords.readFile(text) as? LearnedWordsFile.Refused)?.problem
}
