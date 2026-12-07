package com.example

import com.example.domain.MathProblemGenerator
import com.example.model.DifficultyLevel
import com.example.model.PracticeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MathProblemGeneratorTest {

    @Test
    fun `every mode and difficulty generates 10 valid questions with 4 unique options`() {
        val seededRandom = Random(42)
        for (mode in PracticeMode.entries) {
            for (difficulty in DifficultyLevel.entries) {
                val round = MathProblemGenerator.generateRound(mode, difficulty, seededRandom)
                assertEquals(10, round.size)

                for (q in round) {
                    assertEquals(4, q.options.size)
                    assertEquals(4, q.options.toSet().size)
                    assertTrue(q.options.contains(q.correctAnswer))
                    assertTrue(q.correctAnswer >= 0)

                    when (q.operatorSymbol) {
                        "+" -> assertEquals(q.operandA + q.operandB, q.correctAnswer)
                        "−" -> assertEquals(q.operandA - q.operandB, q.correctAnswer)
                        "×" -> assertEquals(q.operandA * q.operandB, q.correctAnswer)
                        "÷" -> {
                            assertTrue(q.operandB > 0)
                            assertEquals(0, q.operandA % q.operandB)
                            assertEquals(q.operandA / q.operandB, q.correctAnswer)
                        }
                    }
                }
            }
        }
    }

    @Test
    fun `star rewards scale accurately with correct count`() {
        assertEquals(3, MathProblemGenerator.calculateStars(10, 10))
        assertEquals(3, MathProblemGenerator.calculateStars(9, 10))
        assertEquals(2, MathProblemGenerator.calculateStars(8, 10))
        assertEquals(2, MathProblemGenerator.calculateStars(6, 10))
        assertEquals(1, MathProblemGenerator.calculateStars(5, 10))
        assertEquals(1, MathProblemGenerator.calculateStars(3, 10))
        assertEquals(0, MathProblemGenerator.calculateStars(2, 10))
        assertEquals(0, MathProblemGenerator.calculateStars(0, 10))
    }
}
