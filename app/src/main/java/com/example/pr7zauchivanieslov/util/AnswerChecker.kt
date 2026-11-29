package com.example.pr7zauchivanieslov.util

object AnswerChecker {

    fun isCorrect(input: String, expected: String): Boolean {
        val value = input.trim()
        return value.isNotEmpty() && value.equals(expected.trim(), ignoreCase = true)
    }
}
