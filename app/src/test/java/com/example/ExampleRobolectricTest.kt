package com.example

import android.content.Context
import android.content.pm.PackageManager
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.QuizRepository
import com.example.model.DifficultyLevel
import com.example.model.PracticeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app identity and zero permissions match requirements`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Math Quiz", context.getString(R.string.app_name))
        assertEquals("com.goodkids.good_kids", context.packageName)

        val packageInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS
        )
        assertNull(packageInfo.requestedPermissions)
    }

    @Test
    fun `room repository records and clears quiz sessions locally`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repository = QuizRepository(db.quizHistoryDao())
            repository.recordSession(
                mode = PracticeMode.MULTIPLICATION,
                difficulty = DifficultyLevel.INTERMEDIATE,
                correctCount = 9,
                totalQuestions = 10,
                starsEarned = 3,
                durationSeconds = 25
            )

            val sessions = repository.allSessions.first()
            assertEquals(1, sessions.size)
            assertEquals(9, sessions.first().correctCount)
            assertEquals(3, repository.totalStars.first())

            repository.clearAllHistory()
            assertEquals(0, repository.allSessions.first().size)
        } finally {
            db.close()
        }
    }
}
