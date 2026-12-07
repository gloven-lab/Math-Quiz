package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizHistoryDao {
    @Query("SELECT * FROM quiz_history ORDER BY completedAtMillis DESC")
    fun getAllSessions(): Flow<List<QuizSessionEntity>>

    @Query("SELECT SUM(starsEarned) FROM quiz_history")
    fun getTotalStars(): Flow<Int?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: QuizSessionEntity)

    @Query("DELETE FROM quiz_history")
    suspend fun clearAllSessions()
}
