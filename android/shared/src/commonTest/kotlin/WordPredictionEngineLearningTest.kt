package com.vatoo.erick.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WordPredictionEngineLearningTest {

    @Test
    fun aDomainShowsNoEnglishWordsInAnotherLanguage() {
        KeyboardLanguage.entries.filter { it != KeyboardLanguage.ENGLISH }.forEach { language ->
            val engine = WordPredictionEngine.createWithDefaultDictionary(language)
            val startWords = engine.getDefaultSuggestions()
            val nextWords = engine.getNextWordSuggestions("need")

            engine.setPredictionDomain(PredictionDomain.GAMING)

            assertEquals(startWords, engine.getDefaultSuggestions(), "$language")
            assertEquals(nextWords, engine.getNextWordSuggestions("need"), "$language")
        }
    }

    @Test
    fun completionsAreTheMostFrequentWords() {
        val engine = WordPredictionEngine.createWithDefaultDictionary()

        // Many other words come before these in the alphabet
        assertEquals(listOf("say", "she", "so"), engine.getCompletions("s"))
        assertEquals(listOf("the", "that", "this"), engine.getCompletions("th"))
    }

    @Test
    fun exportedLearnedWordsRoundTripIntoNewEngine() {
        val engine = WordPredictionEngine.createWithDefaultDictionary()
        engine.addUserWord("erick", count = 3)

        val serializedProfile = engine.exportLearnedProfile()
        val restoredEngine = WordPredictionEngine.createWithDefaultDictionary()
        restoredEngine.importLearnedProfile(serializedProfile)

        val suggestions = restoredEngine.getSuggestions("eri", limit = 3)
        assertTrue(suggestions.contains("erick"))
    }

    @Test
    fun learnedFrequenciesPromoteFrequentlyUsedWords() {
        val engine = WordPredictionEngine()
        engine.insert("apple", frequency = 10)
        engine.insert("apex", frequency = 10)
        engine.learnWord("apex", count = 5, userAdded = true)

        val suggestions = engine.getSuggestions("ap", limit = 2)
        assertEquals("apex", suggestions.first())
    }

    @Test
    fun learnedBigramsImproveNextWordPredictions() {
        val engine = WordPredictionEngine.createWithDefaultDictionary()
        engine.learnBigram("hello", "erick", count = 3)

        val suggestions = engine.getNextWordSuggestions("hello", limit = 3)
        assertEquals("erick", suggestions.first())
    }

    @Test
    fun predictionDomainBoostsDomainVocabulary() {
        val engine = WordPredictionEngine.createWithDefaultDictionary()

        engine.setPredictionDomain(PredictionDomain.GAMING)

        val suggestions = engine.getSuggestions("pa", limit = 3)
        assertTrue(suggestions.contains("party"))
    }

    @Test
    fun spanishDictionaryLoadsLocalizedSuggestions() {
        val engine = WordPredictionEngine.createWithDefaultDictionary(KeyboardLanguage.SPANISH)

        assertTrue(engine.getDefaultSuggestions(limit = 3).contains("Hola"))
        assertTrue(engine.getSuggestions("ni", limit = 5).contains("niño"))
    }

    @Test
    fun germanDictionaryKeepsEszettWordsAvailable() {
        val engine = WordPredictionEngine.createWithDefaultDictionary(KeyboardLanguage.GERMAN)

        assertTrue(engine.getSuggestions("str", limit = 5).contains("Straße"))
    }

    @Test
    fun aWordShowsInItsDisplayFormAndMatchesInSmallLetters() {
        val engine = WordPredictionEngine()
        engine.insert("Abend", frequency = 10)

        assertTrue(engine.contains("abend"))
        for (typed in listOf("abe", "Abe", "ABEND", "abent")) {
            assertEquals(listOf("Abend"), engine.getSuggestions(typed), typed)
        }

        engine.setBlockedWords(setOf("abend"))
        assertEquals(emptyList(), engine.getSuggestions("abe"))
    }

    @Test
    fun learningKeepsTheDisplayFormOfTheDictionaryOnly() {
        val engine = WordPredictionEngine()
        engine.insert("Abend", frequency = 10)

        engine.learnWord("Abend")
        engine.learnWord("Abendrot", userAdded = true)
        engine.learnBigram("Schöner", "Abend")

        assertEquals(listOf("abendrot", "Abend"), engine.getSuggestions("abe"))
        assertEquals(listOf("Abend"), engine.getNextWordSuggestions("schöner"))
        assertEquals(
            "[meta]\nversion\t2\n[words]\nabend\t1\t0\nabendrot\t1\t1\n[bigrams]\nschöner\tabend\t1\n",
            engine.exportLearnedProfile()
        )
    }

    @Test
    fun aNextWordShowsInTheFormThatFitsTheWordBefore() {
        val engine = WordPredictionEngine.createWithDefaultDictionary(KeyboardLanguage.GERMAN)

        assertTrue("morgen" in engine.getSuggestions("morg"))
        assertEquals("Morgen", engine.getNextWordSuggestions("guten").first())

        engine.learnBigram("guten", "morgen")
        assertEquals("Morgen", engine.getNextWordSuggestions("guten").first())
        assertEquals("morgen", engine.getNextWordSuggestions("bis").first())
    }

    @Test
    fun aCompletionShowsInTheFormThatFitsTheWordBefore() {
        val engine = WordPredictionEngine.createWithDefaultDictionary(KeyboardLanguage.GERMAN)

        assertEquals("Morgen", engine.getSuggestions("mor", previousWord = "guten").first())
        assertTrue("Gute" in engine.getSuggestions("gu", previousWord = "alles"))
        assertEquals("morgen", engine.getSuggestions("mor", previousWord = "bis").first())
        assertEquals("morgen", engine.getSuggestions("morg").first())
    }

    @Test
    fun aWordOfTheListGetsNoBonusForWordsThatTheUserAdded() {
        // An old profile: the list was short then, so almost each typed word counted as added
        val oldProfile = "[words]\njeder\t1\t1\njetzt\t3\t0\njeans\t1\t1\n[bigrams]\n"
        val engine = WordPredictionEngine.createWithDefaultDictionary(KeyboardLanguage.GERMAN)
        engine.importLearnedProfile(oldProfile)

        assertEquals(listOf("jeans", "jetzt", "jeder"), engine.getSuggestions("je"))
        assertTrue("jeder\t1\t1" in engine.exportLearnedProfile())
    }

    @Test
    fun theWordAfterAnElisionIsCompletedAndCorrected() {
        val engine = WordPredictionEngine.createWithDefaultDictionary(KeyboardLanguage.FRENCH)

        assertEquals("l'enfant", engine.getSuggestions("l'enf").first())
        assertEquals("l'enfant", engine.getSuggestions("L'enfan").first())
        assertTrue("d'habiter" in engine.getSuggestions("d'habiterr"))
        // The list has this one as a whole
        assertEquals("l'eau", engine.getSuggestions("l'ea").first())

        engine.setBlockedWords(setOf("l'enfant"))
        assertTrue("l'enfant" !in engine.getSuggestions("l'enf"))
        assertEquals("enfant", engine.getSuggestions("enf").first())
    }

    @Test
    fun anElisionStandsOnlyBeforeAVowelOrAnH() {
        val french = WordPredictionEngine.createWithDefaultDictionary(KeyboardLanguage.FRENCH)

        assertEquals("maison", french.getSuggestions("mais", limit = 5).first { it.startsWith("maiso") })
        assertTrue(french.getSuggestions("l'mais", limit = 5).none { it.startsWith("l'mais") })
        assertTrue(french.getSuggestions("l'maisom", limit = 5).none { it.startsWith("l'mais") })
        assertTrue("l'homme" in french.getSuggestions("l'hom"))
        assertTrue("d'histoire" in french.getSuggestions("d'hist"))
        assertTrue("d'écouter" in french.getSuggestions("d'écout"))
    }

    @Test
    fun aSmallWordAndTheTypedTextAreNotOfferedAfterAnElision() {
        for (language in listOf(KeyboardLanguage.FRENCH, KeyboardLanguage.ITALIAN)) {
            val words = LanguageWords.of(language)!!
            val list = words.frequencies().map { it.first }.toSet()
            val engine = WordPredictionEngine.createWithDefaultDictionary(language)
            for (elision in words.elisions()) {
                for (start in words.notAfterElision() + listOf("e", "u", "o", "est", "ett", "auc", "anchr")) {
                    val typed = elision + start
                    val offered = engine.getSuggestions(typed, limit = 100) - list
                    assertTrue(typed !in offered, typed)
                    assertEquals(emptyList(), offered.filter { it.substringAfter('\'') in words.notAfterElision() }, typed)
                }
            }
        }
        val french = WordPredictionEngine.createWithDefaultDictionary(KeyboardLanguage.FRENCH)
        assertTrue("l'enfant" !in french.getSuggestions("l'enfant"))
        assertEquals("c'est", french.getSuggestions("c'est").first())
        assertEquals("n'est", french.getSuggestions("n'es").first())
    }

    @Test
    fun onlyWholeWordsOfTheListFollowTheFeminineElision() {
        val engine = WordPredictionEngine.createWithDefaultDictionary(KeyboardLanguage.ITALIAN)

        for (word in listOf("un'altra", "un'ora", "un'idea", "un'amica")) {
            assertTrue(word in engine.getSuggestions(word.dropLast(1)), word)
        }
        for (typed in listOf("un'ann", "un'annp", "un'uom", "nessun'ann")) {
            assertEquals(emptyList(), engine.getSuggestions(typed).filter { it.startsWith("un'") || it.startsWith("nessun'") }, typed)
        }
        assertTrue("dell'anno" in engine.getSuggestions("dell'ann"))
    }

    @Test
    fun anOldWordWithAnElisionGetsNoBonus() {
        val engine = WordPredictionEngine.createWithDefaultDictionary(KeyboardLanguage.FRENCH)
        engine.importLearnedProfile("[words]\nl'homme\t1\t1\nl'heure\t3\t0\n[bigrams]\n")

        assertEquals(listOf("l'heure", "l'homme"), engine.getSuggestions("l'h").take(2))
    }

    @Test
    fun anEnglishWordOfTheListThatTheUserAddedKeepsItsBonus() {
        val engine = WordPredictionEngine.createWithDefaultDictionary()
        engine.importLearnedProfile("[words]\nthrough\t1\t1\nthe\t9\t0\n[bigrams]\n")

        assertEquals("through", engine.getSuggestions("th").first())
    }

    @Test
    fun exportedProfilesIncludeVersionHeaderAndLegacyProfilesStillImport() {
        val engine = WordPredictionEngine.createWithDefaultDictionary()
        engine.addUserWord("erick", count = 2)

        val serializedProfile = engine.exportLearnedProfile()
        assertTrue(serializedProfile.contains("[meta]"))
        assertTrue(serializedProfile.contains("version\t2"))

        val legacyProfile = "[words]\nerick\t2\t1\n[bigrams]\nhello\terick\t3\n"
        val restoredEngine = WordPredictionEngine.createWithDefaultDictionary()
        restoredEngine.importLearnedProfile(legacyProfile)

        val suggestions = restoredEngine.getSuggestions("eri", limit = 3)
        assertTrue(suggestions.contains("erick"))
    }
}