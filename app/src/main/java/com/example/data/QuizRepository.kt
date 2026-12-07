package com.example.data

import com.example.model.DifficultyLevel
import com.example.model.PracticeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class QuizRepository(private val dao: QuizHistoryDao) {
    val allSessions: Flow<List<QuizSessionEntity>> = dao.getAllSessions()

    val totalStars: Flow<Int> = dao.getTotalStars().map { it ?: 0 }

    suspend fun recordSession(
        mode: PracticeMode,
        difficulty: DifficultyLevel,
        correctCount: Int,
        totalQuestions: Int,
        starsEarned: Int,
        durationSeconds: Int
    ) {
        dao.insertSession(
            QuizSessionEntity(
                mode = mode.id,
                difficulty = difficulty.id,
                correctCount = correctCount,
                totalQuestions = totalQuestions,
                starsEarned = starsEarned,
                durationSeconds = durationSeconds,
                completedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun clearAllHistory() {
        dao.clearAllSessions()
    }
}
