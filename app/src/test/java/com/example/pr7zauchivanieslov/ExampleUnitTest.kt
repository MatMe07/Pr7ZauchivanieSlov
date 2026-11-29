package com.example.pr7zauchivanieslov

import com.example.pr7zauchivanieslov.util.AnswerChecker
import com.example.pr7zauchivanieslov.util.WordFileParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WordLogicTest {

    @Test
    fun parserReadsWordPairs() {
        val pairs = WordFileParser.parse(listOf("cat=кот", " dog = собака "))

        assertEquals(2, pairs.size)
        assertEquals("cat", pairs[0].word)
        assertEquals("кот", pairs[0].translation)
        assertEquals("dog", pairs[1].word)
        assertEquals("собака", pairs[1].translation)
    }

    @Test
    fun parserSkipsInvalidLines() {
        val pairs = WordFileParser.parse(
            listOf("", "  ", "no separator", "=перевод", "слово=", "house=дом=здание")
        )

        assertEquals(1, pairs.size)
        assertEquals("house", pairs[0].word)
        assertEquals("дом=здание", pairs[0].translation)
    }

    @Test
    fun answerCheckerIgnoresCaseAndSpaces() {
        assertTrue(AnswerChecker.isCorrect("  ДОМ ", "дом"))
        assertTrue(AnswerChecker.isCorrect("кот", "кот"))
    }

    @Test
    fun answerCheckerRejectsBlankAndWrongAnswers() {
        assertFalse(AnswerChecker.isCorrect(" ", "дом"))
        assertFalse(AnswerChecker.isCorrect("кот", "дом"))
    }
}
