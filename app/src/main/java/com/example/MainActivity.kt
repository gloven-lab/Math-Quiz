package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PrivacyScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.state.MathQuizViewModel
import com.example.ui.theme.MathQuizTheme

object MathQuizRoutes {
    const val HOME = "home"
    const val QUIZ = "quiz"
    const val RESULTS = "results"
    const val HISTORY = "history"
    const val PRIVACY = "privacy"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MathQuizTheme {
                MathQuizApp()
            }
        }
    }
}

@Composable
fun MathQuizApp(
    viewModel: MathQuizViewModel = viewModel()
) {
    val navController = rememberNavController()

    val selectedDifficulty by viewModel.selectedDifficulty.collectAsStateWithLifecycle()
    val totalStars by viewModel.totalStars.collectAsStateWithLifecycle()
    val bestScores by viewModel.bestScores.collectAsStateWithLifecycle()
    val allSessions by viewModel.allSessions.collectAsStateWithLifecycle()
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()
    val lastResult by viewModel.lastResult.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = MathQuizRoutes.HOME
    ) {
        composable(MathQuizRoutes.HOME) {
            HomeScreen(
                selectedDifficulty = selectedDifficulty,
                totalStars = totalStars,
                bestScores = bestScores,
                onSelectDifficulty = viewModel::selectDifficulty,
                onStartQuiz = { mode ->
                    viewModel.startQuiz(mode, selectedDifficulty)
                    navController.navigate(MathQuizRoutes.QUIZ)
                },
                onOpenHistory = {
                    navController.navigate(MathQuizRoutes.HISTORY)
                },
                onOpenPrivacy = {
                    navController.navigate(MathQuizRoutes.PRIVACY)
                }
            )
        }

        composable(MathQuizRoutes.QUIZ) {
            QuizScreen(
                quizState = quizState,
                onSelectOption = viewModel::submitAnswer,
                onExitQuiz = {
                    navController.popBackStack(MathQuizRoutes.HOME, inclusive = false)
                },
                onRoundCompleted = {
                    viewModel.consumeRoundCompletion()
                    navController.navigate(MathQuizRoutes.RESULTS) {
                        popUpTo(MathQuizRoutes.QUIZ) { inclusive = true }
                    }
                }
            )
        }

        composable(MathQuizRoutes.RESULTS) {
            ResultsScreen(
                result = lastResult,
                onPlayAgain = {
                    val mode = lastResult?.mode ?: quizState.mode
                    val diff = lastResult?.difficulty ?: selectedDifficulty
                    viewModel.startQuiz(mode, diff)
                    navController.navigate(MathQuizRoutes.QUIZ) {
                        popUpTo(MathQuizRoutes.RESULTS) { inclusive = true }
                    }
                },
                onBackHome = {
                    navController.popBackStack(MathQuizRoutes.HOME, inclusive = false)
                }
            )
        }

        composable(MathQuizRoutes.HISTORY) {
            HistoryScreen(
                sessions = allSessions,
                totalStars = totalStars,
                onBack = { navController.popBackStack() },
                onClearHistory = viewModel::clearHistory
            )
        }

        composable(MathQuizRoutes.PRIVACY) {
            PrivacyScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
