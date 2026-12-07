package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_history")
data class QuizSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mode: String,
    val difficulty: String,
    val correctCount: Int,
    val totalQuestions: Int,
    val starsEarned: Int,
    val durationSeconds: Int,
    val completedAtMillis: Long = System.currentTimeMillis()
)
