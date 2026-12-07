package com.example.model

import androidx.annotation.StringRes
import com.example.R

enum class PracticeMode(
    val id: String,
    val symbol: String,
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int
) {
    ADDITION(
        id = "ADDITION",
        symbol = "+",
        titleRes = R.string.mode_addition,
        descriptionRes = R.string.mode_addition_desc
    ),
    SUBTRACTION(
        id = "SUBTRACTION",
        symbol = "−",
        titleRes = R.string.mode_subtraction,
        descriptionRes = R.string.mode_subtraction_desc
    ),
    MULTIPLICATION(
        id = "MULTIPLICATION",
        symbol = "×",
        titleRes = R.string.mode_multiplication,
        descriptionRes = R.string.mode_multiplication_desc
    ),
    DIVISION(
        id = "DIVISION",
        symbol = "÷",
        titleRes = R.string.mode_division,
        descriptionRes = R.string.mode_division_desc
    ),
    MIXED(
        id = "MIXED",
        symbol = "★",
        titleRes = R.string.mode_mixed,
        descriptionRes = R.string.mode_mixed_desc
    );

    companion object {
        fun fromId(id: String): PracticeMode =
            entries.firstOrNull { it.id == id } ?: ADDITION
    }
}

enum class DifficultyLevel(
    val id: String,
    val starCount: Int,
    @StringRes val titleRes: Int,
    @StringRes val hintRes: Int
) {
    BEGINNER(
        id = "BEGINNER",
        starCount = 1,
        titleRes = R.string.difficulty_beginner,
        hintRes = R.string.difficulty_beginner_hint
    ),
    INTERMEDIATE(
        id = "INTERMEDIATE",
        starCount = 2,
        titleRes = R.string.difficulty_intermediate,
        hintRes = R.string.difficulty_intermediate_hint
    ),
    MASTER(
        id = "MASTER",
        starCount = 3,
        titleRes = R.string.difficulty_master,
        hintRes = R.string.difficulty_master_hint
    );

    companion object {
        fun fromId(id: String): DifficultyLevel =
            entries.firstOrNull { it.id == id } ?: BEGINNER
    }
}

data class MathQuestion(
    val index: Int,
    val operandA: Int,
    val operandB: Int,
    val operatorSymbol: String,
    val correctAnswer: Int,
    val options: List<Int>,
    val sourceMode: PracticeMode
)
