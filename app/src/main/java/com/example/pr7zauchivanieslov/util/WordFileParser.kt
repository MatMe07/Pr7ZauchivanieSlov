package com.example.pr7zauchivanieslov.util

data class WordPair(
    val word: String,
    val translation: String
)

object WordFileParser {

    fun parse(lines: List<String>): List<WordPair> = lines.mapNotNull { rawLine ->
        val line = rawLine.trim().removePrefix("\uFEFF").trim()
        if (line.isEmpty()) return@mapNotNull null

        val parts = line.split('=', limit = 2)
        if (parts.size != 2) return@mapNotNull null

        val word = parts[0].trim()
        val translation = parts[1].trim()
        if (word.isEmpty() || translation.isEmpty()) null else WordPair(word, translation)
    }
}
