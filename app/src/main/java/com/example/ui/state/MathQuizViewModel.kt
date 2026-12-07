package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.QuizRepository
import com.example.data.QuizSessionEntity
import com.example.domain.MathProblemGenerator
import com.example.model.DifficultyLevel
import com.example.model.MathQuestion
import com.example.model.PracticeMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizUiState(
    val mode: PracticeMode = PracticeMode.ADDITION,
    val difficulty: DifficultyLevel = DifficultyLevel.BEGINNER,
    val questions: List<MathQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val correctCount: Int = 0,
    val selectedOption: Int? = null,
    val isAnswerCorrect: Boolean? = null,
    val startedAtMillis: Long = 0L,
    val isRoundCompleted: Boolean = false
) {
    val currentQuestion: MathQuestion?
        get() = questions.getOrNull(currentIndex)
}

data class QuizResultSummary(
    val mode: PracticeMode,
    val difficulty: DifficultyLevel,
    val correctCount: Int,
    val totalQuestions: Int,
    val starsEarned: Int,
    val durationSeconds: Int,
    val isNewHighScore: Boolean
)

class MathQuizViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: QuizRepository = QuizRepository(
        AppDatabase.getInstance(application).quizHistoryDao()
    )

    private val _selectedDifficulty = MutableStateFlow(DifficultyLevel.BEGINNER)
    val selectedDifficulty: StateFlow<DifficultyLevel> = _selectedDifficulty.asStateFlow()

    val allSessions: StateFlow<List<QuizSessionEntity>> = repository.allSessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val totalStars: StateFlow<Int> = repository.totalStars
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val bestScores: StateFlow<Map<Pair<PracticeMode, DifficultyLevel>, Int>> =
        allSessions.map { sessions ->
            sessions.groupBy {
                PracticeMode.fromId(it.mode) to DifficultyLevel.fromId(it.difficulty)
            }.mapValues { (_, list) ->
                list.maxOf { it.correctCount }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    private val _quizState = MutableStateFlow(QuizUiState())
    val quizState: StateFlow<QuizUiState> = _quizState.asStateFlow()

    private val _lastResult = MutableStateFlow<QuizResultSummary?>(null)
    val lastResult: StateFlow<QuizResultSummary?> = _lastResult.asStateFlow()

    fun selectDifficulty(difficulty: DifficultyLevel) {
        _selectedDifficulty.value = difficulty
    }

    fun startQuiz(mode: PracticeMode, difficulty: DifficultyLevel = _selectedDifficulty.value) {
        _selectedDifficulty.value = difficulty
        val questions = MathProblemGenerator.generateRound(mode, difficulty)
        _quizState.value = QuizUiState(
            mode = mode,
            difficulty = difficulty,
            questions = questions,
            currentIndex = 0,
            correctCount = 0,
            selectedOption = null,
            isAnswerCorrect = null,
            startedAtMillis = System.currentTimeMillis(),
            isRoundCompleted = false
        )
    }

    fun submitAnswer(chosenOption: Int) {
        val snapshot = _quizState.value
        val question = snapshot.currentQuestion ?: return
        if (snapshot.selectedOption != null || snapshot.isRoundCompleted) return

        val isCorrect = chosenOption == question.correctAnswer
        val updatedCorrectCount = if (isCorrect) snapshot.correctCount + 1 else snapshot.correctCount

        _quizState.update {
            it.copy(
                selectedOption = chosenOption,
                isAnswerCorrect = isCorrect,
                correctCount = updatedCorrectCount
            )
        }

        viewModelScope.launch {
            delay(1050L)
            val latest = _quizState.value
            val nextIndex = latest.currentIndex + 1
            if (nextIndex < latest.questions.size) {
                _quizState.update {
                    it.copy(
                        currentIndex = nextIndex,
                        selectedOption = null,
                        isAnswerCorrect = null
                    )
                }
            } else {
                finishRound(latest)
            }
        }
    }

    private suspend fun finishRound(state: QuizUiState) {
        val total = state.questions.size.coerceAtLeast(1)
        val stars = MathProblemGenerator.calculateStars(state.correctCount, total)
        val elapsedSeconds = ((System.currentTimeMillis() - state.startedAtMillis) / 1000L)
            .toInt()
            .coerceAtLeast(1)
        val previousBest = bestScores.value[state.mode to state.difficulty] ?: -1
        val isNewBest = state.correctCount > 0 && state.correctCount > previousBest

        repository.recordSession(
            mode = state.mode,
            difficulty = state.difficulty,
            correctCount = state.correctCount,
            totalQuestions = total,
            starsEarned = stars,
            durationSeconds = elapsedSeconds
        )

        _lastResult.value = QuizResultSummary(
            mode = state.mode,
            difficulty = state.difficulty,
            correctCount = state.correctCount,
            totalQuestions = total,
            starsEarned = stars,
            durationSeconds = elapsedSeconds,
            isNewHighScore = isNewBest
        )

        _quizState.update { it.copy(isRoundCompleted = true) }
    }

    fun consumeRoundCompletion() {
        _quizState.update { it.copy(isRoundCompleted = false) }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearAllHistory()
        }
    }
}
