package com.sonora.player.ui.util

import java.text.Normalizer
import kotlin.math.abs
import kotlin.math.min

object SearchMatcher {

    fun normalize(input: String): String {
        val decomposed = Normalizer.normalize(input, Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .lowercase()
            .trim()
    }

    /**
     * Returns a relevance score (> 0) if the query matches target, or 0 if no match.
     * Higher scores indicate tighter, more precise matches.
     */
    fun score(query: String, target: String): Int {
        val q = normalize(query)
        val t = normalize(target)
        if (q.isBlank()) return 1
        if (t.isBlank()) return 0

        if (t == q) return 100
        if (t.startsWith(q)) return 90

        val words = t.split(Regex("[\\s\\-_.,()]+")).filter { it.isNotBlank() }
        if (words.any { it == q }) return 85
        if (words.any { it.startsWith(q) }) return 75
        if (t.contains(q)) return 65

        // Multi-word query: require all query tokens to match tightly
        val queryTokens = q.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (queryTokens.size > 1 && queryTokens.all { qt -> words.any { it.contains(qt) } }) {
            return 60
        }

        // Tight fuzzy matching only for queries of length >= 4
        if (q.length < 4) return 0
        val maxDist = if (q.length <= 6) 1 else 2
        val bestWordDist = words
            .filter { abs(it.length - q.length) <= maxDist }
            .minOfOrNull { word -> levenshtein(q, word) }
        return if (bestWordDist != null && bestWordDist <= maxDist) 45 - bestWordDist * 10 else 0
    }

    fun matches(query: String, target: String): Boolean = score(query, target) > 0

    private fun levenshtein(a: String, b: String): Int {
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j
        for (i in 1..a.length) {
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = min(
                    min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        return dp[a.length][b.length]
    }
}
