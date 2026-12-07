package com.example.domain

import com.example.model.DifficultyLevel
import com.example.model.MathQuestion
import com.example.model.PracticeMode
import kotlin.math.max
import kotlin.random.Random

object MathProblemGenerator {

    const val QUESTIONS_PER_ROUND = 10

    fun generateRound(
        mode: PracticeMode,
        difficulty: DifficultyLevel,
        random: Random = Random.Default
    ): List<MathQuestion> {
        val questions = mutableListOf<MathQuestion>()
        val usedSignatures = mutableSetOf<String>()

        val mixedModes = listOf(
            PracticeMode.ADDITION,
            PracticeMode.SUBTRACTION,
            PracticeMode.MULTIPLICATION,
            PracticeMode.DIVISION
        )

        var index = 0
        var safetyCounter = 0
        while (questions.size < QUESTIONS_PER_ROUND && safetyCounter < 250) {
            safetyCounter++
            val actualMode = if (mode == PracticeMode.MIXED) {
                mixedModes[index % mixedModes.size]
            } else {
                mode
            }

            val candidate = createSingleQuestion(
                index = index,
                mode = actualMode,
                difficulty = difficulty,
                random = random
            )
            val signature = "${candidate.operandA}${candidate.operatorSymbol}${candidate.operandB}"
            if (signature !in usedSignatures || safetyCounter > 180) {
                usedSignatures.add(signature)
                questions.add(candidate)
                index++
            }
        }
        return questions
    }

    fun calculateStars(correctCount: Int, totalQuestions: Int = QUESTIONS_PER_ROUND): Int {
        if (totalQuestions <= 0) return 0
        val ratio = correctCount.toFloat() / totalQuestions.toFloat()
        return when {
            ratio >= 0.9f -> 3
            ratio >= 0.6f -> 2
            ratio >= 0.3f -> 1
            else -> 0
        }
    }

    private fun createSingleQuestion(
        index: Int,
        mode: PracticeMode,
        difficulty: DifficultyLevel,
        random: Random
    ): MathQuestion {
        val (a, b, answer, symbol) = when (mode) {
            PracticeMode.ADDITION -> generateAddition(difficulty, random)
            PracticeMode.SUBTRACTION -> generateSubtraction(difficulty, random)
            PracticeMode.MULTIPLICATION -> generateMultiplication(difficulty, random)
            PracticeMode.DIVISION -> generateDivision(difficulty, random)
            PracticeMode.MIXED -> generateAddition(difficulty, random)
        }

        val options = generateOptions(answer, mode, difficulty, random)
        return MathQuestion(
            index = index,
            operandA = a,
            operandB = b,
            operatorSymbol = symbol,
            correctAnswer = answer,
            options = options,
            sourceMode = mode
        )
    }

    private data class EquationParts(
        val a: Int,
        val b: Int,
        val answer: Int,
        val symbol: String
    )

    private fun generateAddition(difficulty: DifficultyLevel, random: Random): EquationParts {
        val (a, b) = when (difficulty) {
            DifficultyLevel.BEGINNER -> random.nextInt(1, 11) to random.nextInt(1, 11)
            DifficultyLevel.INTERMEDIATE -> random.nextInt(10, 51) to random.nextInt(5, 50)
            DifficultyLevel.MASTER -> random.nextInt(25, 251) to random.nextInt(25, 251)
        }
        return EquationParts(a, b, a + b, "+")
    }

    private fun generateSubtraction(difficulty: DifficultyLevel, random: Random): EquationParts {
        val (a, b) = when (difficulty) {
            DifficultyLevel.BEGINNER -> {
                val first = random.nextInt(2, 21)
                val second = random.nextInt(1, first)
                first to second
            }
            DifficultyLevel.INTERMEDIATE -> {
                val first = random.nextInt(20, 100)
                val second = random.nextInt(5, first)
                first to second
            }
            DifficultyLevel.MASTER -> {
                val first = random.nextInt(60, 401)
                val second = random.nextInt(15, first)
                first to second
            }
        }
        return EquationParts(a, b, a - b, "−")
    }

    private fun generateMultiplication(difficulty: DifficultyLevel, random: Random): EquationParts {
        val (a, b) = when (difficulty) {
            DifficultyLevel.BEGINNER -> random.nextInt(1, 6) to random.nextInt(1, 6)
            DifficultyLevel.INTERMEDIATE -> random.nextInt(2, 11) to random.nextInt(2, 11)
            DifficultyLevel.MASTER -> random.nextInt(3, 13) to random.nextInt(4, 16)
        }
        return EquationParts(a, b, a * b, "×")
    }

    private fun generateDivision(difficulty: DifficultyLevel, random: Random): EquationParts {
        val (divisor, quotient) = when (difficulty) {
            DifficultyLevel.BEGINNER -> random.nextInt(1, 6) to random.nextInt(1, 6)
            DifficultyLevel.INTERMEDIATE -> random.nextInt(2, 11) to random.nextInt(2, 11)
            DifficultyLevel.MASTER -> random.nextInt(3, 13) to random.nextInt(3, 16)
        }
        val dividend = divisor * quotient
        return EquationParts(dividend, divisor, quotient, "÷")
    }

    private fun generateOptions(
        correctAnswer: Int,
        mode: PracticeMode,
        difficulty: DifficultyLevel,
        random: Random
    ): List<Int> {
        val distractors = linkedSetOf<Int>()
        val spread = when (difficulty) {
            DifficultyLevel.BEGINNER -> 5
            DifficultyLevel.INTERMEDIATE -> if (mode == PracticeMode.ADDITION || mode == PracticeMode.SUBTRACTION) 12 else 10
            DifficultyLevel.MASTER -> if (mode == PracticeMode.ADDITION || mode == PracticeMode.SUBTRACTION) 25 else 18
        }

        val commonOffsets = listOf(-1, 1, -2, 2, -3, 3, -10, 10, -4, 4, -5, 5)
        var attempts = 0
        while (distractors.size < 3 && attempts < 100) {
            attempts++
            val candidate = if (attempts <= 6 && random.nextBoolean()) {
                correctAnswer + commonOffsets[random.nextInt(commonOffsets.size)]
            } else {
                val minVal = max(0, correctAnswer - spread)
                val maxVal = correctAnswer + spread + 2
                random.nextInt(minVal, maxVal + 1)
            }
            if (candidate >= 0 && candidate != correctAnswer) {
                distractors.add(candidate)
            }
        }

        var fallbackOffset = 1
        while (distractors.size < 3) {
            val candidate = correctAnswer + fallbackOffset
            if (candidate != correctAnswer) {
                distractors.add(candidate)
            }
            fallbackOffset++
        }

        return (distractors.take(3) + correctAnswer).shuffled(random)
    }
}
