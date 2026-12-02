package com.sonora.player.ui.util

import java.text.Normalizer
import kotlin.math.min

object SearchMatcher {

    fun normalize(input: String): String {
        val decomposed = Normalizer.normalize(input, Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .lowercase()
            .trim()
    }

    fun matches(query: String, target: String): Boolean {
        val q = normalize(query)
        val t = normalize(target)
        if (q.isBlank()) return true
        if (t.contains(q)) return true
        if (q.length < 3) return false

        // Token-level fuzzy match allowing 1-2 typos
        val maxDist = if (q.length <= 5) 1 else 2
        val tokens = t.split(" ", "-", "_")
        return tokens.any { token ->
            token.length >= 2 && levenshtein(q, token.take(q.length + 1)) <= maxDist
        }
    }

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
