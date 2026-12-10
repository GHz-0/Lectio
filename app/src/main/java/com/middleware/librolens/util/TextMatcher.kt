package com.middleware.librolens.util

import java.text.Normalizer
import java.util.Locale
import kotlin.math.max

/** Normaliza OCR y títulos antes de comparar coincidencias bibliográficas. */
object TextMatcher {
    fun isUsableLine(value: String): Boolean {
        val letters = value.count(Char::isLetter)
        val digits = value.count(Char::isDigit)
        val symbols = value.count { !it.isLetterOrDigit() && !it.isWhitespace() }
        return letters >= 3 && digits < letters && symbols <= value.length * 0.3
    }

    fun normalize(value: String): String =
        Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace("\\p{Mn}+".toRegex(), "")
            .replace("[^a-z0-9]+".toRegex(), " ")
            .trim()
            .replace("\\s+".toRegex(), " ")

    /** Puntuación de 0..1 que combina distancia de edición y coincidencia de palabras. */
    fun similarity(query: String, title: String): Double {
        val left = normalize(query)
        val right = normalize(title)
        if (left.isBlank() || right.isBlank()) return 0.0
        if (left == right || right.contains(left) || left.contains(right)) {
            return max(0.72, minOf(left.length, right.length).toDouble() / max(left.length, right.length))
        }
        val edit = 1.0 - levenshtein(left, right).toDouble() / max(left.length, right.length)
        val leftWords = left.split(' ').filter(String::isNotBlank).toSet()
        val rightWords = right.split(' ').filter(String::isNotBlank).toSet()
        val wordScore = if (leftWords.isEmpty()) 0.0 else
            leftWords.intersect(rightWords).size.toDouble() / leftWords.size
        return (edit * 0.55 + wordScore * 0.45).coerceIn(0.0, 1.0)
    }

    private fun levenshtein(first: String, second: String): Int {
        var previous = IntArray(second.length + 1) { it }
        for (i in first.indices) {
            val current = IntArray(second.length + 1)
            current[0] = i + 1
            for (j in second.indices) {
                val substitution = previous[j] + if (first[i] == second[j]) 0 else 1
                current[j + 1] = minOf(previous[j + 1] + 1, current[j] + 1, substitution)
            }
            previous = current
        }
        return previous[second.length]
    }
}
