package com.vatoo.erick.shared

/**
 * Trie-based word prediction engine that provides:
 * 1. Word completions based on a typed prefix
 * 2. Spelling corrections for common typos (edit distance)
 * 3. Frequency-weighted suggestions
 */
class WordPredictionEngine {

    private val root = TrieNode()
    private var wordCount = 0
    // Bigram map: previousWord -> nextWord -> frequency
    private val bigrams = mutableMapOf<String, MutableMap<String, Int>>()
    // The same pair -> the next word with its capitals: German has "bis morgen", but "guten Morgen"
    private val nextWordDisplayForms = mutableMapOf<Pair<String, String>, String>()
    private var learned = LearnedProfile()
    // Default suggestions when no context is available
    private var defaultSuggestions = listOf("I", "The", "Hello")
    // The most common words first
    private var commonWords = emptyList<String>()
    private var activeDomain: PredictionDomain = PredictionDomain.GENERAL
    private var isEnglish = true
    // The words of the domain packs are English
    private val domainPack get() = if (isEnglish) domainPacks[activeDomain] else null
    private var blockedWords = emptySet<String>()
    // Words such as the French "l'", which the next word joins
    private var elisions = emptySet<String>()
    private var elisionsOfWholeWords = emptySet<String>()
    private var notAfterElision = emptySet<String>()

    // ── Trie data structure ──

    private class TrieNode {
        val children = mutableMapOf<Char, TrieNode>()
        var isWord = false
        // False for a word that ERICK only learned
        var isInWordList = false
        var frequency = 0
        // How a suggestion shows the word, when that is not in small letters: a German noun has a capital
        var displayForm: String? = null
    }

    fun insert(word: String, frequency: Int = 1) {
        insertNode(word, frequency)?.isInWordList = true
    }

    private fun insertNode(word: String, frequency: Int): TrieNode? {
        if (word.isBlank()) return null
        val text = word.trim()
        val lower = text.lowercase()
        var node = root
        for (ch in lower) {
            node = node.children.getOrPut(ch) { TrieNode() }
        }
        if (text != lower) node.displayForm = text
        if (!node.isWord) wordCount++
        node.isWord = true
        node.frequency = maxOf(node.frequency, frequency)
        return node
    }

    fun insertBigram(word: String, nextWord: String, frequency: Int = 1) {
        val key = word.lowercase().trim()
        val value = nextWord.lowercase().trim()
        if (key.isBlank() || value.isBlank()) return
        val map = bigrams.getOrPut(key) { mutableMapOf() }
        map[value] = maxOf(map[value] ?: 0, frequency)
        nextWordDisplayForms[key to value] = nextWord.trim()
    }

    fun learnWord(word: String, count: Int = 1, userAdded: Boolean = false) {
        val normalized = normalizeWord(word)
        if (normalized.isBlank()) return
        insertNode(normalized, frequency = 1)
        learned.wordCounts[normalized] = (learned.wordCounts[normalized] ?: 0) + count.coerceAtLeast(1)
        if (userAdded) {
            learned.addedWords += normalized
        }
    }

    fun addUserWord(word: String, count: Int = 1) {
        learnWord(word, count = count, userAdded = true)
    }

    fun learnBigram(previousWord: String, nextWord: String, count: Int = 1) {
        val previous = normalizeWord(previousWord)
        val next = normalizeWord(nextWord)
        if (previous.isBlank() || next.isBlank()) return
        val map = learned.pairCounts.getOrPut(previous) { mutableMapOf() }
        map[next] = (map[next] ?: 0) + count.coerceAtLeast(1)
    }

    fun setPredictionDomain(domain: PredictionDomain) {
        activeDomain = domain
    }

    /** Replaces the words that no suggestion may show. They stay in the dictionary and the learned profile. */
    fun setBlockedWords(words: Set<String>) {
        blockedWords = words.mapNotNull(WordBlocklist::normalize).toSet()
    }

    private fun isBlocked(word: String): Boolean = word.lowercase() in blockedWords

    fun contains(word: String): Boolean = findNode(word.lowercase().trim())?.isWord == true

    private fun isInWordList(lower: String): Boolean = findNode(lower)?.isInWordList == true

    /** ERICK also learns a typo, so a word that is not in the word list counts only after some uses. A tap is two. */
    private fun isKnownWord(lower: String): Boolean =
        isInWordList(lower) || (learned.wordCounts[lower] ?: 0) >= USES_OF_A_KNOWN_WORD

    private fun findNode(lower: String): TrieNode? {
        var node = root
        for (ch in lower) {
            node = node.children[ch] ?: return null
        }
        return node
    }

    /** The word with its capitals. A next word of [previousWord] has its own form. */
    private fun displayForm(lower: String, previousWord: String = ""): String =
        nextWordDisplayForms[previousWord.lowercase().trim() to lower] ?: findNode(lower)?.displayForm ?: lower

    // ── Elisions ──

    fun isElision(word: String): Boolean = word.lowercase() in elisions

    /** Returns the elision at the start of [word], such as "l'" in "l'maison", or "" when no other word follows it. */
    fun elisionBefore(word: String): String =
        word.substring(0, word.indexOf('\'') + 1).takeIf { it != word && isElision(it) }.orEmpty()

    /** Returns the word that ERICK learns: "maison" for "l'maison", but "l'eau", which the word list has as a whole. */
    fun withoutElision(word: String): String =
        if (isInWordList(word.lowercase())) word else word.removePrefix(elisionBefore(word))

    /** An elision stands only before the sound of a vowel: "l'école" and "l'homme", but "la maison". */
    private fun canFollowElision(word: String): Boolean =
        word.first().lowercaseChar() in STARTS_AFTER_ELISION && word !in notAfterElision

    /** Puts the elision of [typed] in front of each of the [words] that can follow it. */
    private fun joinToElision(typed: String, words: List<String>): List<String> {
        val elision = elisionBefore(typed)
        if (elision in elisionsOfWholeWords) return emptyList()
        return words.filter(::canFollowElision).map { elision + it }.filterNot { it == typed || isBlocked(it) }
    }

    // ── Word completion ──

    /**
     * Returns up to [limit] word completions for the given [prefix],
     * sorted by frequency (descending).
     */
    fun getCompletions(prefix: String, limit: Int = 3, previousWord: String = ""): List<String> {
        if (prefix.isBlank()) return emptyList()
        val lower = prefix.lowercase().trim()

        // Navigate to prefix node
        val node = findNode(lower) ?: return emptyList()

        // Collect all words under this prefix
        val results = mutableListOf<Pair<String, Int>>() // word -> frequency
        collectWords(node, StringBuilder(lower), results)

        return results
            .sortedWith(
                compareByDescending<Pair<String, Int>> { scoreWordCandidate(it.first, it.second, exactMatch = it.first == lower) }
                    .thenBy { it.first.length }
                    .thenBy { it.first }
            )
            .take(limit)
            .map { displayForm(it.first, previousWord) }
    }

    /** Completes the word behind an elision, and keeps the elision in front of it. */
    private fun getCompletionsAfterElision(word: String, limit: Int): List<String> {
        val elision = elisionBefore(word)
        if (elision.isEmpty()) return emptyList()
        return joinToElision(word, getCompletions(word.removePrefix(elision), limit = Int.MAX_VALUE)).take(limit)
    }

    private fun collectWords(
        node: TrieNode,
        current: StringBuilder,
        results: MutableList<Pair<String, Int>>
    ) {
        if (node.isWord && !isBlocked(current.toString())) {
            results.add(current.toString() to node.frequency)
        }
        for ((ch, child) in node.children) {
            current.append(ch)
            collectWords(child, current, results)
            current.deleteAt(current.length - 1)
        }
    }

    // ── Autocorrect / spelling correction ──

    /**
     * Returns up to [limit] spelling corrections for [word] with at most [maxDistance] mistakes: a letter that is
     * missing, extra or wrong, or two letters next to each other that are swapped (edit distance).
     * Only returns corrections that are different from the input word.
     */
    fun getCorrections(word: String, limit: Int = 3, maxDistance: Int = 2, previousWord: String = ""): List<String> {
        if (word.isBlank()) return emptyList()
        val lower = word.lowercase().trim()
        return rankedCorrections(lower, maxDistance).take(limit).map { displayForm(it, previousWord) }
    }

    /** All corrections of [lower] that are [possible] in their place. A word that is not must not change the order. */
    private fun rankedCorrections(
        lower: String,
        maxDistance: Int,
        possible: (String) -> Boolean = { true }
    ): List<String> {
        // If the word is already correct, no corrections needed. A blocked word may be a learned typo.
        if (isKnownWord(lower) && !isBlocked(lower)) return emptyList()

        val candidates = mutableListOf<CorrectionCandidate>()
        collectCorrectionCandidates(root, StringBuilder(), lower, IntArray(lower.length + 1) { it }, null, maxDistance, candidates)

        val ranked = candidates.filter { it.word != lower && possible(it.word) }.sortedWith(
            compareBy<CorrectionCandidate> { it.distance }
                .thenByDescending { scoreWordCandidate(it.word, it.frequency, exactMatch = false) }
                .thenBy { it.word.length }
                .thenBy { it.word }
        )
        return ranked.groupBy { it.distance }.values
            .flatMap(::withOneLearnedWordInFront)
            .map { it.word }
    }

    /**
     * A learned word has a high score, but it can be a typo itself. So the best real word comes first, and only one
     * learned word comes before the other real words: "the" keeps its place, and so does a name that the user added.
     */
    private fun withOneLearnedWordInFront(ranked: List<CorrectionCandidate>): List<CorrectionCandidate> {
        val (realWords, learnedWords) = ranked.partition { isKnownWord(it.word) }
        return realWords.take(1) + learnedWords.take(1) + realWords.drop(1) + learnedWords.drop(1)
    }

    private class CorrectionCandidate(val word: String, val frequency: Int, val distance: Int)

    /**
     * [distances] is the last row of the edit distance table: the distance from [current] to each start of [target].
     * [earlier] is the row before it, without the last letter of [current].
     * A longer word has at least the smallest distance of the last row, so the search can stop where that is too many.
     * A swap does not change this: it adds one to the row before, and no row is more than one above the row before it.
     */
    private fun collectCorrectionCandidates(
        node: TrieNode,
        current: StringBuilder,
        target: String,
        distances: IntArray,
        earlier: IntArray?,
        maxDistance: Int,
        results: MutableList<CorrectionCandidate>
    ) {
        if (node.isWord && distances.last() <= maxDistance && !isBlocked(current.toString())) {
            results.add(CorrectionCandidate(current.toString(), node.frequency, distances.last()))
        }

        if (distances.min() > maxDistance) return

        val lastLetter = current.lastOrNull()
        for ((ch, child) in node.children) {
            current.append(ch)
            val next = nextDistances(distances, ch, target)
            if (earlier != null) allowSwap(next, earlier, lastLetter, ch, target)
            collectCorrectionCandidates(child, current, target, next, distances, maxDistance, results)
            current.deleteAt(current.length - 1)
        }
    }

    /** Where [target] has [lastLetter] and [letter] in the other order, both together are one mistake. */
    private fun allowSwap(next: IntArray, earlier: IntArray, lastLetter: Char?, letter: Char, target: String) {
        for (i in 1..target.lastIndex) {
            if (target[i - 1] == letter && target[i] == lastLetter) next[i + 1] = minOf(next[i + 1], earlier[i - 1] + 1)
        }
    }

    private fun nextDistances(previous: IntArray, letter: Char, target: String): IntArray {
        val next = IntArray(previous.size)
        next[0] = previous[0] + 1
        for (i in target.indices) {
            val replaced = previous[i] + if (target[i] == letter) 0 else 1
            next[i + 1] = minOf(replaced, previous[i + 1] + 1, next[i] + 1)
        }
        return next
    }

    // ── Suggestion API (unified completions + corrections + next-word) ──

    /**
     * Returns up to [limit] suggestions for the current word.
     * Prioritizes exact-prefix completions, then fills with corrections.
     * Works with any prefix length including single characters.
     * The [previousWord] only decides the capitals: "guten Morgen", but "bis morgen".
     */
    fun getSuggestions(currentWord: String, limit: Int = 3, previousWord: String = ""): List<String> {
        if (currentWord.isBlank()) return emptyList()
        val lower = currentWord.lowercase().trim()

        val completions = getCompletions(lower, limit, previousWord).ifEmpty { getCompletionsAfterElision(lower, limit) }
        if (completions.size >= limit) return completions

        // Fill remaining slots with corrections (only for 2+ char words)
        if (lower.length >= 2) {
            val completionSet = completions.toSet()
            val elision = elisionBefore(lower)
            val correctionsAfterElision = if (elision.isEmpty() || contains(lower)) emptyList()
            else joinToElision(lower, rankedCorrections(lower.removePrefix(elision), maxDistance = 1, ::canFollowElision).map(::displayForm))
            val corrections = (getCorrections(lower, limit, maxDistance = 1, previousWord) + correctionsAfterElision)
                .distinct()
                .filter { it !in completionSet && it != lower }
            return (completions + corrections).take(limit)
        }

        return completions
    }

    /**
     * Returns the default suggestions at the start of a sentence, and in any other place up to [limit] next-word
     * predictions based on the previous word, or common words when none is known.
     */
    fun getNextWordSuggestions(
        previousWord: String,
        limit: Int = 3,
        isSentenceStart: Boolean = previousWord.isBlank()
    ): List<String> {
        if (isSentenceStart) return getDefaultSuggestions(limit)

        val lower = previousWord.lowercase().trim()
        val combined = mutableMapOf<String, Int>()
        bigrams[lower]?.forEach { (word, frequency) ->
            combined[word] = frequency
        }
        learned.pairCounts[lower]?.forEach { (word, frequency) ->
            combined[word] = (combined[word] ?: 0) + (frequency * 1_000)
        }
        domainPack?.nextWordBoosts?.get(lower)?.forEach { (word, frequency) ->
            combined[word] = (combined[word] ?: 0) + frequency
        }
        combined.keys.removeAll(::isBlocked)
        if (combined.isEmpty()) return getCommonWords(lower, limit)
        return combined.entries
            .sortedByDescending { it.value }
            .take(limit)
            .map { displayForm(it.key, previousWord) }
    }

    /**
     * Returns default suggestions for when no context is available
     * (e.g., start of input or after punctuation).
     */
    fun getDefaultSuggestions(limit: Int = 3): List<String> {
        return (domainPack?.defaultSuggestions.orEmpty() + defaultSuggestions)
            .distinct()
            .filterNot(::isBlocked)
            .take(limit)
    }

    private fun getCommonWords(previousWord: String, limit: Int): List<String> =
        commonWords
            .filter { it != previousWord && !isBlocked(it) && (!isElision(previousWord) || canFollowElision(it)) }
            .take(limit)

    internal fun hasLearned(word: String): Boolean = word in learned.wordCounts

    fun exportLearnedProfile(): String = learned.serialize()

    fun importLearnedProfile(serializedProfile: String) {
        learned = LearnedProfile.parse(serializedProfile)
        learned.wordCounts.keys.forEach { insertNode(it, frequency = 1) }
    }

    private fun normalizeWord(word: String): String {
        return word.lowercase().trim()
    }

    private fun scoreWordCandidate(word: String, baseFrequency: Int, exactMatch: Boolean): Int {
        val learnedFrequency = learned.wordCounts[word] ?: 0
        // The lists of the other languages were short before, so old profiles have most common words as added
        val countsAsAdded = isEnglish || !isInWordList(withoutElision(word))
        val userBoost = if (word in learned.addedWords && countsAsAdded) 50_000 else 0
        val exactBoost = if (exactMatch) 20_000 else 0
        val domainBoost = domainPack?.wordBoosts?.get(word) ?: 0
        return exactBoost + userBoost + domainBoost + (learnedFrequency * 1_000) + baseFrequency
    }

    // ── Built-in dictionary ──

    companion object {
        private const val USES_OF_A_KNOWN_WORD = 3

        // An "h" is silent in these words. French also has "l'y" and "d'y".
        private const val STARTS_AFTER_ELISION = "aàâäeéèêëiîïíoôöóuùûühyœæ"

        private data class DomainPack(
            val defaultSuggestions: List<String>,
            val wordBoosts: Map<String, Int>,
            val nextWordBoosts: Map<String, List<Pair<String, Int>>>
        )

        private val domainPacks = mapOf(
            PredictionDomain.GENERAL to DomainPack(
                defaultSuggestions = emptyList(),
                wordBoosts = emptyMap(),
                nextWordBoosts = emptyMap()
            ),
            PredictionDomain.CONVERSATION to DomainPack(
                defaultSuggestions = listOf("Hey", "Thanks", "See"),
                wordBoosts = mapOf(
                    "hey" to 8_000,
                    "thanks" to 8_000,
                    "yep" to 7_000,
                    "nope" to 7_000,
                    "later" to 6_000,
                    "omw" to 7_500,
                    "lol" to 7_500,
                    "text" to 5_500
                ),
                nextWordBoosts = mapOf(
                    "see" to listOf("you" to 3_000),
                    "talk" to listOf("soon" to 2_800),
                    "on" to listOf("my" to 2_500),
                    "be" to listOf("there" to 2_700)
                )
            ),
            PredictionDomain.PRODUCTIVITY to DomainPack(
                defaultSuggestions = listOf("Project", "Meeting", "Review"),
                wordBoosts = mapOf(
                    "agenda" to 8_000,
                    "meeting" to 9_000,
                    "schedule" to 8_500,
                    "deadline" to 8_000,
                    "project" to 9_000,
                    "status" to 7_500,
                    "review" to 8_500,
                    "followup" to 7_500
                ),
                nextWordBoosts = mapOf(
                    "follow" to listOf("up" to 3_200),
                    "project" to listOf("update" to 3_000),
                    "meeting" to listOf("notes" to 3_100),
                    "send" to listOf("review" to 2_900)
                )
            ),
            PredictionDomain.ACCESSIBILITY to DomainPack(
                defaultSuggestions = listOf("Please", "Support", "Access"),
                wordBoosts = mapOf(
                    "access" to 9_000,
                    "support" to 8_500,
                    "assistive" to 8_000,
                    "device" to 7_000,
                    "therapy" to 7_500,
                    "caregiver" to 8_000,
                    "fatigue" to 6_500,
                    "mobility" to 7_000
                ),
                nextWordBoosts = mapOf(
                    "need" to listOf("support" to 3_200),
                    "please" to listOf("help" to 3_100),
                    "access" to listOf("needs" to 2_900),
                    "assistive" to listOf("device" to 3_000)
                )
            ),
            PredictionDomain.GAMING to DomainPack(
                defaultSuggestions = listOf("Party", "Match", "Quest"),
                wordBoosts = mapOf(
                    "quest" to 8_000,
                    "raid" to 8_500,
                    "party" to 8_500,
                    "build" to 7_500,
                    "craft" to 7_000,
                    "spawn" to 7_500,
                    "match" to 8_000,
                    "boss" to 7_500,
                    "heal" to 7_000,
                    "ping" to 6_500,
                    "fps" to 7_000
                ),
                nextWordBoosts = mapOf(
                    "good" to listOf("game" to 3_200),
                    "party" to listOf("up" to 3_000),
                    "need" to listOf("heal" to 3_100),
                    "boss" to listOf("fight" to 3_000)
                )
            )
        )

        /**
         * Creates a WordPredictionEngine pre-loaded with a common English dictionary.
         * Words are assigned frequency tiers so common words rank higher.
         */
        fun createWithDefaultDictionary(language: KeyboardLanguage = KeyboardLanguage.ENGLISH): WordPredictionEngine {
            val engine = WordPredictionEngine()
            val words = LanguageWords.of(language)
            if (words == null) {
                loadDefaultDictionary(engine)
            } else {
                engine.isEnglish = false
                loadLanguageResources(engine, words)
                engine.defaultSuggestions = KeyboardLanguageProfiles.profile(language).defaultSuggestions
            }
            return engine
        }

        private fun loadDefaultDictionary(engine: WordPredictionEngine) {
            // Tier 1: Ultra-common words (freq 1000)
            val tier1 = listOf(
                "the", "be", "to", "of", "and", "a", "in", "that", "have", "i",
                "it", "for", "not", "on", "with", "he", "as", "you", "do", "at",
                "this", "but", "his", "by", "from", "they", "we", "say", "her", "she",
                "or", "an", "will", "my", "one", "all", "would", "there", "their",
                "what", "so", "up", "out", "if", "about", "who", "get", "which", "go",
                "me", "when", "make", "can", "like", "time", "no", "just", "him",
                "know", "take", "people", "into", "year", "your", "good", "some",
                "could", "them", "see", "other", "than", "then", "now", "look",
                "only", "come", "its", "over", "think", "also", "back", "after",
                "use", "two", "how", "our", "work", "first", "well", "way", "even",
                "new", "want", "because", "any", "these", "give", "day", "most", "us",
                "is", "are", "was", "were", "been", "has", "had", "did", "does",
                "am", "being", "having", "doing", "going", "got", "getting",
                "very", "much", "more", "many", "too", "here", "where"
            )

            // Tier 2: Common words (freq 500)
            val tier2 = listOf(
                "great", "help", "through", "long", "right", "own", "still", "find",
                "while", "last", "might", "before", "old", "never", "world", "life",
                "same", "another", "should", "home", "big", "tell", "end", "does",
                "move", "try", "kind", "hand", "call", "keep", "turn", "between",
                "need", "every", "each", "made", "really", "already", "start",
                "always", "place", "off", "under", "three", "began", "show",
                "house", "both", "number", "part", "name", "being", "read", "run",
                "small", "set", "put", "always", "high", "live", "left", "down",
                "ask", "may", "change", "around", "little", "head", "thought",
                "still", "found", "few", "side", "next", "without", "stop",
                "open", "close", "best", "better", "ever", "enough", "line", "hear",
                "water", "food", "money", "group", "point", "city", "sure", "real",
                "word", "quite", "soon", "done", "family", "love", "school",
                "children", "country", "night", "away", "again", "room", "body",
                "morning", "friend", "book", "problem", "nothing", "face", "door",
                "play", "feel", "together", "until", "hard", "power", "story",
                "today", "important", "young", "different", "second", "woman",
                "early", "white", "girl", "man", "boy", "game", "eyes", "case",
                "state", "company", "service"
            )

            // Tier 3: Everyday words (freq 200)
            val tier3 = listOf(
                "happy", "beautiful", "believe", "please", "thank", "sorry",
                "hello", "goodbye", "tomorrow", "yesterday", "tonight",
                "together", "today", "always", "sometimes", "often", "usually",
                "never", "maybe", "probably", "possible", "actually", "already",
                "information", "business", "government", "question", "answer",
                "experience", "example", "because", "different", "important",
                "understand", "remember", "interest", "complete", "continue",
                "country", "between", "through", "against", "however", "although",
                "address", "animal", "weather", "music", "color", "picture",
                "computer", "phone", "email", "message", "number", "program",
                "system", "market", "health", "education", "language",
                "kitchen", "window", "garden", "office", "meeting", "project",
                "develop", "create", "build", "design", "write", "paper",
                "report", "heart", "light", "table", "watch", "walk",
                "travel", "smile", "laugh", "drive", "sleep", "dream",
                "eat", "drink", "break", "think", "learn", "teach",
                "speak", "listen", "follow", "happen", "include",
                "provide", "consider", "appear", "allow", "discuss",
                "receive", "expect", "suggest", "produce", "offer",
                "support", "require", "prepare", "accept", "decision",
                "simple", "strong", "clear", "certain", "special",
                "reason", "minute", "moment", "person", "result"
            )

            // Tier 4: Extended vocabulary (freq 100)
            val tier4 = listOf(
                "about", "above", "across", "after", "afternoon", "again",
                "almost", "along", "anything", "apply", "area",
                "attention", "available", "ball", "bank", "basis", "become",
                "before", "behind", "below", "beside", "blood", "blue",
                "board", "bottom", "bring", "brother", "building", "buy",
                "camera", "carry", "catch", "center", "chair",
                "character", "check", "church", "class", "clean", "clothes",
                "collect", "college", "common", "compare", "concern",
                "condition", "connect", "control", "corner", "cost",
                "cover", "cross", "current", "cut", "daily", "dance",
                "dark", "daughter", "dead", "deal", "deep", "degree",
                "describe", "detail", "determine", "dinner", "direct",
                "discover", "distance", "doctor", "draw", "dress",
                "drop", "during", "edge", "effect", "effort", "either",
                "energy", "enjoy", "enter", "environment", "equal",
                "especially", "evening", "event", "exactly", "explain",
                "express", "extra", "eye", "fail", "fall", "fast",
                "father", "fear", "figure", "fill", "final", "finger",
                "finish", "fire", "floor", "fly", "foot", "force",
                "foreign", "forget", "form", "forward", "four", "free",
                "front", "full", "fun", "future", "general", "glass",
                "goal", "gold", "green", "ground", "grow", "guess",
                "gun", "hair", "half", "hang", "happen", "hour",
                "husband", "idea", "imagine", "industry", "inside",
                "instead", "issue", "job", "join", "jump", "king",
                "knowledge", "land", "late", "law", "lay", "lead",
                "letter", "level", "lie", "list", "lose", "lot",
                "low", "machine", "main", "major", "matter", "mean",
                "measure", "media", "medical", "member", "memory",
                "mention", "middle", "might", "military", "million",
                "mind", "miss", "model", "modern", "month", "mother",
                "mountain", "mouth", "myself", "nation", "natural",
                "near", "necessary", "news", "nice", "north", "note",
                "notice", "oil", "once", "opportunity", "order",
                "outside", "page", "paint", "parent", "particular",
                "pass", "past", "patient", "pay", "peace", "perform",
                "period", "pick", "piece", "plan", "plant", "player",
                "please", "policy", "political", "poor", "popular",
                "position", "positive", "pressure", "pretty", "price",
                "private", "process", "professional", "protect", "prove",
                "public", "pull", "push", "raise", "range", "rate",
                "reach", "record", "red", "reduce", "region",
                "relate", "remain", "remove", "repeat", "replace",
                "represent", "research", "resource", "rest", "return",
                "reveal", "rich", "rise", "risk", "road", "rock",
                "role", "rule", "safe", "save", "scene", "season",
                "seat", "sell", "send", "senior", "sense", "serious",
                "serve", "seven", "share", "short", "shot", "sign",
                "significant", "similar", "since", "single", "sister",
                "sit", "situation", "six", "size", "skill", "social",
                "society", "soldier", "somebody", "someone", "song",
                "sort", "sound", "south", "space", "spend", "sport",
                "spring", "staff", "stage", "stand", "standard", "star",
                "stock", "store", "street", "student", "study", "style",
                "subject", "success", "summer", "surface", "table",
                "technology", "television", "ten", "test", "themselves",
                "theory", "thing", "thousand", "threat", "throw",
                "tie", "top", "total", "tough", "toward", "trade",
                "traditional", "training", "treat", "tree", "trial",
                "trip", "trouble", "true", "truth", "type", "unit",
                "value", "various", "view", "visit", "voice", "vote",
                "wait", "wall", "want", "war", "west", "whatever",
                "whole", "wide", "wife", "win", "wish", "wonder",
                "worker", "wrong", "yard", "yeah", "young"
            )

            for (w in tier1) engine.insert(w, tier1.size + 1 - tier1.indexOf(w) + 900)
            for (w in tier2) engine.insert(w, 500)
            for (w in tier3) engine.insert(w, 200)
            for (w in tier4) engine.insert(w, 100)

            // ── Bigram data (next-word predictions) ──
            loadBigrams(engine)
            loadDomainVocabulary(engine)

            // Default suggestions for start of input
            engine.defaultSuggestions = listOf("I", "The", "Hello")
            engine.commonWords = tier1
        }

        private fun loadLanguageResources(engine: WordPredictionEngine, words: LanguageWords) {
            engine.elisions = words.elisions()
            engine.elisionsOfWholeWords = words.elisionsOfWholeWords()
            engine.notAfterElision = words.notAfterElision()
            engine.commonWords = words.mostCommon()
            words.frequencies().forEach { (word, frequency) ->
                engine.insert(word, frequency)
            }
            words.nextWords().forEach { (word, nextWords) ->
                nextWords.forEach { (nextWord, frequency) ->
                    engine.insertBigram(word, nextWord, frequency)
                }
            }
        }

        private fun loadDomainVocabulary(engine: WordPredictionEngine) {
            val extraWords = buildSet {
                domainPacks.values.forEach { pack ->
                    addAll(pack.defaultSuggestions.map { it.lowercase() })
                    addAll(pack.wordBoosts.keys)
                    addAll(pack.nextWordBoosts.keys)
                    pack.nextWordBoosts.values.forEach { boostedWords ->
                        addAll(boostedWords.map { it.first })
                    }
                }
            }
            extraWords.forEach { word ->
                engine.insert(word, frequency = 80)
            }
        }

        private fun loadBigrams(engine: WordPredictionEngine) {
            val bigramData = mapOf(
                "i" to listOf("am" to 1000, "have" to 900, "was" to 800, "will" to 700, "can" to 600, "think" to 500, "know" to 450, "want" to 400, "like" to 350, "need" to 300),
                "you" to listOf("are" to 1000, "can" to 800, "have" to 700, "will" to 600, "know" to 500, "want" to 400, "need" to 350, "should" to 300),
                "he" to listOf("is" to 1000, "was" to 900, "will" to 700, "has" to 600, "would" to 500, "can" to 400, "said" to 350),
                "she" to listOf("is" to 1000, "was" to 900, "will" to 700, "has" to 600, "would" to 500, "can" to 400, "said" to 350),
                "it" to listOf("is" to 1000, "was" to 900, "will" to 700, "would" to 600, "can" to 500, "has" to 400),
                "we" to listOf("are" to 1000, "have" to 800, "can" to 700, "will" to 600, "need" to 500, "should" to 400, "were" to 350),
                "they" to listOf("are" to 1000, "have" to 800, "will" to 700, "can" to 600, "were" to 500, "would" to 400),
                "the" to listOf("best" to 800, "first" to 700, "same" to 600, "most" to 500, "other" to 450, "next" to 400, "new" to 350, "last" to 300, "world" to 250),
                "my" to listOf("name" to 1000, "own" to 600, "life" to 500, "family" to 400, "friend" to 350, "phone" to 300, "house" to 250, "self" to 200),
                "is" to listOf("a" to 900, "the" to 800, "not" to 700, "very" to 500, "that" to 400, "it" to 350, "good" to 300),
                "are" to listOf("you" to 900, "not" to 700, "the" to 600, "there" to 500, "we" to 400, "they" to 350),
                "was" to listOf("a" to 800, "the" to 700, "not" to 600, "very" to 500, "it" to 400, "going" to 350),
                "have" to listOf("a" to 900, "been" to 800, "to" to 700, "the" to 600, "not" to 500, "you" to 400),
                "has" to listOf("been" to 900, "a" to 700, "the" to 600, "not" to 500, "to" to 400),
                "do" to listOf("you" to 1000, "not" to 800, "it" to 700, "the" to 500, "this" to 400),
                "does" to listOf("not" to 900, "it" to 700, "the" to 500, "this" to 400),
                "did" to listOf("you" to 900, "not" to 800, "the" to 600, "it" to 500, "he" to 400),
                "will" to listOf("be" to 1000, "have" to 700, "not" to 600, "you" to 500, "the" to 400),
                "would" to listOf("be" to 900, "like" to 800, "have" to 700, "you" to 600, "not" to 500),
                "can" to listOf("you" to 900, "be" to 700, "i" to 600, "we" to 500, "the" to 400),
                "could" to listOf("be" to 800, "have" to 700, "you" to 600, "not" to 500),
                "should" to listOf("be" to 800, "have" to 700, "i" to 600, "we" to 500, "not" to 400),
                "what" to listOf("is" to 1000, "are" to 800, "do" to 700, "the" to 500, "about" to 400, "time" to 350),
                "how" to listOf("are" to 1000, "do" to 800, "is" to 700, "much" to 600, "many" to 500, "about" to 400),
                "there" to listOf("is" to 1000, "are" to 900, "was" to 700, "were" to 600),
                "that" to listOf("is" to 900, "was" to 700, "the" to 600, "it" to 500, "you" to 400),
                "this" to listOf("is" to 1000, "was" to 700, "the" to 500, "will" to 400),
                "not" to listOf("a" to 700, "the" to 600, "be" to 500, "have" to 400, "sure" to 350),
                "with" to listOf("the" to 800, "a" to 700, "you" to 600, "my" to 500, "his" to 400),
                "for" to listOf("the" to 800, "a" to 700, "you" to 600, "me" to 500, "your" to 400),
                "in" to listOf("the" to 900, "a" to 700, "my" to 500, "this" to 400, "your" to 350),
                "on" to listOf("the" to 900, "a" to 600, "my" to 500, "your" to 400, "this" to 350),
                "at" to listOf("the" to 800, "a" to 600, "home" to 500, "all" to 400, "least" to 350),
                "to" to listOf("the" to 900, "be" to 800, "do" to 700, "get" to 600, "go" to 500, "have" to 400, "make" to 350),
                "of" to listOf("the" to 1000, "a" to 700, "my" to 500, "this" to 400, "it" to 350),
                "and" to listOf("the" to 800, "i" to 700, "a" to 600, "it" to 500, "we" to 400),
                "but" to listOf("i" to 800, "the" to 700, "it" to 600, "he" to 500, "we" to 400),
                "or" to listOf("the" to 600, "a" to 500, "not" to 400, "you" to 350),
                "if" to listOf("you" to 900, "the" to 700, "i" to 600, "it" to 500, "we" to 400),
                "so" to listOf("i" to 700, "much" to 600, "that" to 500, "the" to 400, "many" to 350),
                "just" to listOf("a" to 700, "the" to 600, "like" to 500, "want" to 400, "need" to 350),
                "very" to listOf("much" to 800, "good" to 700, "well" to 600, "happy" to 500, "important" to 400),
                "good" to listOf("morning" to 1000, "night" to 800, "job" to 600, "luck" to 500, "to" to 400),
                "thank" to listOf("you" to 1000, "god" to 400),
                "thanks" to listOf("for" to 900, "a" to 400),
                "please" to listOf("let" to 700, "help" to 600, "be" to 500, "do" to 400),
                "name" to listOf("is" to 1000),
                "going" to listOf("to" to 1000),
                "want" to listOf("to" to 1000, "a" to 500, "the" to 400),
                "need" to listOf("to" to 900, "a" to 600, "the" to 500),
                "like" to listOf("to" to 800, "a" to 600, "the" to 500, "it" to 400, "this" to 350),
                "love" to listOf("you" to 1000, "it" to 600, "the" to 400, "to" to 350),
                "know" to listOf("that" to 700, "how" to 600, "what" to 500, "if" to 400, "the" to 350),
                "think" to listOf("that" to 700, "it" to 600, "about" to 500, "so" to 400, "the" to 350),
                "see" to listOf("you" to 800, "the" to 600, "it" to 500, "if" to 400),
                "come" to listOf("back" to 700, "to" to 600, "here" to 500, "in" to 400),
                "go" to listOf("to" to 900, "back" to 600, "home" to 500, "out" to 400),
                "get" to listOf("the" to 700, "a" to 600, "it" to 500, "to" to 400, "out" to 350),
                "take" to listOf("a" to 700, "the" to 600, "it" to 500, "care" to 400),
                "make" to listOf("a" to 700, "the" to 600, "it" to 500, "sure" to 400),
                "look" to listOf("at" to 800, "like" to 600, "for" to 500, "good" to 400),
                "no" to listOf("one" to 700, "problem" to 600, "thanks" to 500, "way" to 400),
                "yes" to listOf("i" to 700, "please" to 500, "it" to 400),
                "hello" to listOf("how" to 700, "my" to 500, "there" to 400),
                "hi" to listOf("how" to 700, "there" to 500, "my" to 400),
                "nice" to listOf("to" to 800, "job" to 500, "day" to 400),
                "happy" to listOf("birthday" to 800, "to" to 600, "new" to 400),
                "new" to listOf("year" to 700, "york" to 500, "to" to 400),
                "let" to listOf("me" to 900, "us" to 700, "the" to 500, "it" to 400),
                "all" to listOf("the" to 800, "of" to 600, "right" to 500, "about" to 400),
                "been" to listOf("a" to 700, "to" to 600, "the" to 500, "in" to 400)
            )

            for ((word, nextWords) in bigramData) {
                for ((nextWord, freq) in nextWords) {
                    engine.insertBigram(word, nextWord, freq)
                }
            }
        }
    }
}
