package com.vatoo.erick.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PredictionProfileBundleTest {

    @Test
    fun bundleRoundTripsMultipleLanguages() {
        val serialized = PredictionProfileBundle.serialize(
            mapOf(
                KeyboardLanguage.ENGLISH to "[meta]\nversion\t2\n",
                KeyboardLanguage.SPANISH to "[words]\nniño\t3\t1\n[bigrams]\nhola\tamigo\t2\n"
            )
        )

        val restored = PredictionProfileBundle.deserialize(serialized)

        assertEquals("[meta]\nversion\t2\n", restored[KeyboardLanguage.ENGLISH])
        assertEquals("[words]\nniño\t3\t1\n[bigrams]\nhola\tamigo\t2\n", restored[KeyboardLanguage.SPANISH])
    }

    @Test
    fun legacyProfilesStillImportAsEnglish() {
        val legacyProfile = "[words]\nerick\t2\t1\n[bigrams]\nhello\terick\t3\n"

        val restored = PredictionProfileBundle.deserialize(legacyProfile)

        assertEquals(legacyProfile, restored[KeyboardLanguage.ENGLISH])
        assertTrue(restored.keys.contains(KeyboardLanguage.ENGLISH))
    }

    // What a newer version of ERICK could store: a language, a line, a section and a column that this one does not know
    private val newerEnglish = "[meta]\nversion\t3\nsource\tphone\n[words]\nerick\t7\t1\t2027-01-02\nhello\t3\t0\n" +
        "[bigrams]\nhello\terick\t4\tevening\n[phrases]\ngood morning erick\t2\t1\nsee you\t5\t0\n"
    private val newerStart = "[prediction-profiles]\nversion\t2\n"
    private val unknownParts = "profile\tKLINGON\t[words]\\nqapla\\t3\\t1\\n\ndevice\ttablet\n"
    private val newerBundle = newerStart + "profile\tENGLISH\t" +
        newerEnglish.replace("\t", "\\t").replace("\n", "\\n") + "\n" + unknownParts

    @Test
    fun anUnknownLanguageAndANewerVersionStayInTheStoredText() {
        val profiles = PredictionProfileBundle.deserialize(newerBundle)

        assertEquals(setOf(KeyboardLanguage.ENGLISH), profiles.keys)
        assertEquals(newerBundle, PredictionProfileBundle.serialize(profiles, stored = newerBundle))
        assertEquals(newerStart + unknownParts, PredictionProfileBundle.serialize(emptyMap(), stored = newerBundle))
    }

    @Test
    fun aProfileFromANewerVersionKeepsItsUnknownParts() {
        val engine = WordPredictionEngine()

        engine.importLearnedProfile(newerEnglish)
        assertEquals(newerEnglish, engine.exportLearnedProfile())

        // The lines of the unknown section are no word pairs
        assertEquals(listOf("erick"), engine.getNextWordSuggestions("hello"))
        engine.learnWord("erick")
        assertEquals(newerEnglish.replace("erick\t7\t1", "erick\t8\t1"), engine.exportLearnedProfile())
    }

    @Test
    fun changesOnTheLearnedWordsScreenKeepTheUnknownParts() {
        val english = KeyboardLanguage.ENGLISH
        val added = LearnedWords.addWord(newerBundle, english, "new")
        val deleted = LearnedWords.deleteWord(newerBundle, english, "erick")

        for (text in listOf(added, deleted, LearnedWords.clearWords(newerBundle, english))) {
            assertTrue(text.startsWith(newerStart), text)
            assertTrue(text.endsWith(unknownParts), text)
        }
        assertEquals(
            newerEnglish.replace("[bigrams]", "new\t1\t1\n[bigrams]"),
            PredictionProfileBundle.deserialize(added)[english]
        )
        // A deleted word also leaves the parts that ERICK does not know
        assertEquals(
            "[meta]\nversion\t3\nsource\tphone\n[words]\nhello\t3\t0\n[bigrams]\n[phrases]\nsee you\t5\t0\n",
            PredictionProfileBundle.deserialize(deleted)[english]
        )
    }

    @Test
    fun aDeletedWordTakesAnUnknownLineAwayOnlyForItsFirstColumn() {
        val kept = listOf("see you\terick\t5", "ericka\t2\t1", "[colors]", "blue\terick")
        val profile = profileOf(
            "[meta]", "version\t3", "erick\tphone", "[words]", "erick\t7\t1", "[bigrams]",
            "[phrases]", "good morning Erick\t2\t1", "ERICK\t1", *kept.toTypedArray()
        )

        val deleted = LearnedWords.deleteWord(bundleOf(profile), KeyboardLanguage.ENGLISH, "erick")

        assertEquals(
            profileOf("[meta]", "version\t3", "erick\tphone", "[words]", "[bigrams]", "[phrases]", *kept.toTypedArray()),
            PredictionProfileBundle.deserialize(deleted)[KeyboardLanguage.ENGLISH]
        )
    }

    @Test
    fun anUnknownValueOfAKnownColumnStaysAsItWasWritten() {
        val profile = profileOf("[meta]", "version\t3-beta", "[words]", "erick\t7\t2", "hello\t3\t\tnote", "[bigrams]")
        val engine = WordPredictionEngine()
        engine.importLearnedProfile(profile)
        assertEquals(profile, engine.exportLearnedProfile())

        engine.learnWord("erick")
        assertEquals(profile.replace("erick\t7", "erick\t8"), engine.exportLearnedProfile())

        // Now ERICK knows the value: the user added the word
        engine.learnWord("erick", userAdded = true)
        assertEquals(profile.replace("erick\t7\t2", "erick\t9\t1"), engine.exportLearnedProfile())
    }

    @Test
    fun aLineBeforeTheFirstSectionStays() {
        val profile = profileOf("format\tcompact", "[meta]", "version\t2", "[words]", "erick\t7\t1", "[bigrams]")
        val engine = WordPredictionEngine()

        engine.importLearnedProfile(profile)

        assertEquals(profile, engine.exportLearnedProfile())
    }

    @Test
    fun aFourthColumnOnAProfileLineOfTheBundleStays() {
        val english = KeyboardLanguage.ENGLISH
        val profile = profileOf("[meta]", "version\t2", "[words]", "erick\t7\t1", "[bigrams]")
        val stored = bundleOf(profile).trimEnd('\n') + "\tphone\t2027-01-02\n"

        assertEquals(mapOf(english to profile), PredictionProfileBundle.deserialize(stored))
        assertEquals(
            bundleOf(profile.replace("[bigrams]", "new\t1\t1\n[bigrams]")).trimEnd('\n') + "\tphone\t2027-01-02\n",
            LearnedWords.addWord(stored, english, "new")
        )
        assertEquals("", LearnedWords.clearWords(stored, english))
    }

    @Test
    fun aFourthColumnStaysWhenTheProfileIsEmpty() {
        val stored = "[prediction-profiles]\nversion\t1\nprofile\tENGLISH\t\tphone\n"
        val spanish = profileOf("[meta]", "version\t2", "[words]", "hola\t1\t1", "[bigrams]")

        assertEquals(stored, PredictionProfileBundle.serialize(PredictionProfileBundle.deserialize(stored), stored))
        assertEquals(
            stored + bundleOf(spanish).substringAfter("version\t1\n").replace("ENGLISH", "SPANISH"),
            LearnedWords.addWord(stored, KeyboardLanguage.SPANISH, "hola")
        )
    }

    @Test
    fun aBundleVersionThatIsNotAWholeNumberStays() {
        val profile = profileOf("[meta]", "version\t2", "[words]", "erick\t7\t1", "[bigrams]")
        for (version in listOf("2.1", "2-beta", "2\tphone")) {
            val stored = bundleOf(profile).replaceFirst("version\t1\n", "version\t$version\n")
            assertEquals(stored, PredictionProfileBundle.serialize(PredictionProfileBundle.deserialize(stored), stored))
        }
        for (version in listOf("", "\t", "\t0")) {
            val stored = bundleOf(profile).replaceFirst("version\t1\n", "version$version\n")
            assertEquals(bundleOf(profile), PredictionProfileBundle.serialize(PredictionProfileBundle.deserialize(stored), stored))
        }
    }

    private fun profileOf(vararg lines: String): String = lines.joinToString("") { "$it\n" }

    private fun bundleOf(profile: String): String = PredictionProfileBundle.serialize(mapOf(KeyboardLanguage.ENGLISH to profile))
}
