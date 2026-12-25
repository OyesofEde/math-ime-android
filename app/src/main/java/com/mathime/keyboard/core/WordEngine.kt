package com.mathime.keyboard.core

import java.util.Locale
import kotlin.math.ln
import kotlin.math.min

/**
 * Word suggestion backbone (English words only, no math-sign prediction):
 * frequency dictionary + prefix index + bounded edit-distance correction
 * (incl. transposition, teh -> the) + personal-usage boost. Pure Kotlin,
 * local only, designed for <2ms per keystroke on low-end phones: prefix
 * candidates come from a 2-letter bucket, correction scans only words of
 * similar length sharing the first letter (or swapped first two).
 *
 * Ranking: score = frequency + match bonus - correction cost + personal.
 *   frequency = 100 - 10*ln(rank+1)      (rank 0 = "the")
 *   exact word +50, prefix +30 - extra letters, correction -25 (edit 1),
 *   transposition -15, personal boost +4/use capped at +40.
 */
object WordEngine {

    private val mathTerms = setOf(
        "integral", "derivative", "theorem", "equation", "algebra", "geometry",
        "calculus", "fraction", "numerator", "denominator", "triangle",
        "probability", "logarithm", "exponent", "polynomial", "coefficient",
        "variable", "function", "matrix", "vector", "physics", "mathematics"
    )

    private val byPrefix2: Map<String, List<Int>> by lazy {
        val map = HashMap<String, MutableList<Int>>()
        WordDictionary.words.forEachIndexed { index, word ->
            map.getOrPut(word.take(2)) { ArrayList() } += index
        }
        map
    }

    private val rankOf: Map<String, Int> by lazy {
        WordDictionary.words.withIndex().associate { (i, w) -> w to i }
    }

    fun isWordChar(ch: Char): Boolean = ch.isLetter() || ch == '\''

    /**
     * Top [limit] suggestions for the word being typed. Empty for private
     * fields, very short input with no exact match value, or non-letters.
     * Capitalization follows the typed word (The / THE).
     */
    fun suggest(
        currentWord: String,
        personalWords: Map<String, Int> = emptyMap(),
        privateMode: Boolean = false,
        limit: Int = 3
    ): List<String> {
        if (privateMode || currentWord.isEmpty()) return emptyList()
        val typed = currentWord.lowercase(Locale.ROOT)
        if (!typed.all { it.isLetter() || it == '\'' }) return emptyList()

        val scores = HashMap<String, Double>()
        fun offer(word: String, score: Double) {
            val old = scores[word]
            if (old == null || score > old) scores[word] = score
        }
        fun freq(rank: Int): Double {
            val word = WordDictionary.words.getOrNull(rank)
            val effective = when {
                word in mathTerms -> 800
                rank >= 7000 -> 2500
                else -> rank
            }
            return 100.0 - 10.0 * ln(effective + 1.0)
        }
        fun personal(word: String) = 18.0 * min(1.0, ln(1.0 + (personalWords[word] ?: 0)) / ln(32.0))

        // Exact + prefix candidates from the 2-letter bucket (1-letter: scan
        // buckets starting with that letter via dictionary order cap).
        val bucket: List<Int> = if (typed.length >= 2) {
            byPrefix2[typed.take(2)].orEmpty()
        } else {
            WordDictionary.words.indices.filter {
                WordDictionary.words[it].startsWith(typed)
            }.take(400)
        }
        for (index in bucket) {
            val word = WordDictionary.words[index]
            when {
                word == typed -> offer(word, freq(index) + 50 + personal(word))
                word.startsWith(typed) ->
                    offer(word, freq(index) + 30 - (word.length - typed.length) + personal(word))
            }
        }

        // Typo correction: bounded edit distance 1, transposition cheaper.
        // Only when typed length >= 3 and it is not already a known word
        // with strong prefix results.
        val mixedCase = currentWord.drop(1).any { it.isUpperCase() } &&
            currentWord.any { it.isLowerCase() }
        if (typed.length >= 3 && typed !in rankOf && !mixedCase) {
            // dont -> don't, cant -> can't (apostrophe omitted)
            for ((index, word) in WordDictionary.words.withIndex()) {
                if ('\'' in word && word.replace("'", "") == typed) {
                    offer(word, freq(index) + 20 + personal(word))
                }
            }
            val firstLetters = setOf(typed[0], typed[1])
            for ((index, word) in WordDictionary.words.withIndex()) {
                if (word[0] !in firstLetters) continue
                if (kotlin.math.abs(word.length - typed.length) > 1) continue
                val cost = when {
                    isTransposition(typed, word) -> 15.0
                    editDistanceAtMost1(typed, word) ->
                        if (isNeighborSubstitution(typed, word)) 18.0 else 25.0
                    else -> continue
                }
                offer(word, freq(index) - cost + personal(word))
            }
        }

        // Personal words not in dictionary can still be suggested by prefix.
        for ((word, count) in personalWords) {
            if (word.startsWith(typed) && word != typed) {
                offer(word, 40.0 + min(count, 10) * 4.0 - (word.length - typed.length))
            }
        }

        return scores.entries
            .sortedWith(compareByDescending<Map.Entry<String, Double>> { it.value }
                .thenBy { rankOf[it.key] ?: Int.MAX_VALUE })
            .take(limit)
            .map { applyCase(it.key, currentWord) }
    }

    fun applyCase(word: String, typed: String): String = when {
        typed.length > 1 && typed.all { !it.isLetter() || it.isUpperCase() } ->
            word.uppercase(Locale.ROOT)
        typed.firstOrNull()?.isUpperCase() == true ->
            word.replaceFirstChar { it.titlecase(Locale.ROOT) }
        word == "i" -> "I"
        else -> word
    }

    /** Learn a finished word; returns updated map (capped, private-safe). */
    fun learn(
        personalWords: Map<String, Int>,
        word: String,
        privateMode: Boolean
    ): Map<String, Int> {
        if (privateMode) return personalWords
        val w = word.lowercase(Locale.ROOT)
        if (w.length < 3 || !w.all { it.isLetter() || it == '\'' }) return personalWords
        val next = LinkedHashMap(personalWords)
        next[w] = min((next[w] ?: 0) + 1, 50)
        while (next.size > KeyboardState.MAX_PERSONAL_WORDS) {
            val weakest = next.entries.minByOrNull { it.value }?.key ?: break
            if (weakest == w) break
            next.remove(weakest)
        }
        return next
    }

    private val neighborRows = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")

    /** True if the single differing letter is a QWERTY neighbour (Luna). */
    private fun isNeighborSubstitution(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var diff = -1
        for (i in a.indices) if (a[i] != b[i]) {
            if (diff >= 0) return false
            diff = i
        }
        if (diff < 0) return false
        return neighborRows.any { row ->
            val x = row.indexOf(a[diff]); val y = row.indexOf(b[diff])
            x >= 0 && y >= 0 && kotlin.math.abs(x - y) == 1
        }
    }

    private fun isTransposition(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var first = -1
        var second = -1
        for (i in a.indices) {
            if (a[i] != b[i]) {
                if (first < 0) first = i else if (second < 0) second = i else return false
            }
        }
        return first >= 0 && second == first + 1 &&
            a[first] == b[second] && a[second] == b[first]
    }

    private fun editDistanceAtMost1(a: String, b: String): Boolean {
        if (a == b) return true
        val (short, long) = if (a.length <= b.length) a to b else b to a
        if (long.length - short.length > 1) return false
        var i = 0
        var j = 0
        var edits = 0
        while (i < short.length && j < long.length) {
            if (short[i] == long[j]) {
                i++; j++
            } else {
                edits++
                if (edits > 1) return false
                if (short.length == long.length) i++
                j++
            }
        }
        return true
    }
}
