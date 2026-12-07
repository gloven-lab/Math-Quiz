package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.MathQuestion
import com.example.ui.state.QuizUiState
import com.example.ui.theme.LocalMathQuizColors

@Composable
fun QuizScreen(
    quizState: QuizUiState,
    onSelectOption: (Int) -> Unit,
    onExitQuiz: () -> Unit,
    onRoundCompleted: () -> Unit
) {
    val extendedColors = LocalMathQuizColors.current
    val haptics = LocalHapticFeedback.current
    var showExitDialog by remember { mutableStateOf(false) }

    LaunchedEffect(quizState.isRoundCompleted) {
        if (quizState.isRoundCompleted) {
            onRoundCompleted()
        }
    }

    LaunchedEffect(quizState.selectedOption) {
        if (quizState.selectedOption != null) {
            haptics.performHapticFeedback(
                if (quizState.isAnswerCorrect == true) {
                    HapticFeedbackType.LongPress
                } else {
                    HapticFeedbackType.TextHandleMove
                }
            )
        }
    }

    BackHandler {
        showExitDialog = true
    }

    val question = quizState.currentQuestion
    val totalQuestions = quizState.questions.size.coerceAtLeast(1)
    val progress = ((quizState.currentIndex + if (quizState.selectedOption != null) 1 else 0).toFloat() / totalQuestions.toFloat())
        .coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "quizProgress"
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Bar
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            IconButton(
                                onClick = { showExitDialog = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("quiz_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_back),
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.quiz_question_counter,
                                    (quizState.currentIndex + 1).coerceAtMost(totalQuestions),
                                    totalQuestions
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = extendedColors.starContainer,
                            border = BorderStroke(1.5.dp, extendedColors.star.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = stringResource(R.string.cd_star_earned),
                                    tint = extendedColors.star,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = quizState.correctCount.toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = extendedColors.onStarContainer
                                )
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(CircleShape),
                        color = extendedColors.styleFor(quizState.mode).accent,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }

                // Equation Card + Instant Feedback Banner
                if (question != null) {
                    AnimatedContent(
                        targetState = question,
                        transitionSpec = {
                            (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                                (slideOutHorizontally { -it / 3 } + fadeOut())
                        },
                        label = "questionSlide",
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) { activeQuestion ->
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            QuestionDisplayCard(
                                question = activeQuestion,
                                difficultyTitle = stringResource(quizState.difficulty.titleRes)
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.animation.AnimatedVisibility(
                                    visible = quizState.selectedOption != null,
                                    enter = fadeIn(),
                                    exit = fadeOut()
                                ) {
                                    FeedbackBanner(
                                        isCorrect = quizState.isAnswerCorrect == true,
                                        correctAnswer = activeQuestion.correctAnswer
                                    )
                                }
                            }
                        }
                    }

                    // 2x2 Large Multiple-Choice Options
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        activeOptionRows(
                            question = question,
                            selectedOption = quizState.selectedOption,
                            onSelectOption = onSelectOption
                        )
                    }
                }
            }
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.quiz_exit_title),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.quiz_exit_message),
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                Button(onClick = {
                    showExitDialog = false
                    onExitQuiz()
                }) {
                    Text(stringResource(R.string.quiz_exit_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text(stringResource(R.string.quiz_exit_cancel))
                }
            }
        )
    }
}

@Composable
private fun QuestionDisplayCard(
    question: MathQuestion,
    difficultyTitle: String
) {
    val extendedColors = LocalMathQuizColors.current
    val modeStyle = extendedColors.styleFor(question.sourceMode)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(2.dp, modeStyle.accent.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = modeStyle.container
            ) {
                Text(
                    text = "${stringResource(question.sourceMode.titleRes)} • $difficultyTitle",
                    style = MaterialTheme.typography.labelLarge,
                    color = modeStyle.onContainer,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${question.operandA}",
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(14.dp))
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(modeStyle.container),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = question.operatorSymbol,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = modeStyle.accent
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = "${question.operandB}",
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = "= ?",
                    style = MaterialTheme.typography.displayLarge,
                    color = modeStyle.accent
                )
            }
        }
    }
}

@Composable
private fun FeedbackBanner(
    isCorrect: Boolean,
    correctAnswer: Int
) {
    val extendedColors = LocalMathQuizColors.current
    val bgColor = if (isCorrect) extendedColors.successContainer else extendedColors.wrongContainer
    val textColor = if (isCorrect) extendedColors.onSuccessContainer else extendedColors.onWrongContainer
    val iconColor = if (isCorrect) extendedColors.success else extendedColors.wrong

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(1.5.dp, iconColor.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                contentDescription = stringResource(
                    if (isCorrect) R.string.cd_correct_icon else R.string.cd_wrong_icon
                ),
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = if (isCorrect) {
                    stringResource(R.string.quiz_feedback_correct)
                } else {
                    stringResource(R.string.quiz_feedback_wrong, correctAnswer)
                },
                style = MaterialTheme.typography.titleMedium,
                color = textColor,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun activeOptionRows(
    question: MathQuestion,
    selectedOption: Int?,
    onSelectOption: (Int) -> Unit
) {
    val options = question.options
    options.chunked(2).forEachIndexed { rowIdx, pair ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            pair.forEachIndexed { colIdx, optionValue ->
                val optionIndex = rowIdx * 2 + colIdx
                AnswerOptionButton(
                    value = optionValue,
                    isSelected = selectedOption == optionValue,
                    isCorrectOption = optionValue == question.correctAnswer,
                    hasAnswered = selectedOption != null,
                    onClick = { onSelectOption(optionValue) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("answer_option_$optionIndex")
                )
            }
        }
    }
}

@Composable
private fun AnswerOptionButton(
    value: Int,
    isSelected: Boolean,
    isCorrectOption: Boolean,
    hasAnswered: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = LocalMathQuizColors.current

    val targetContainer = when {
        !hasAnswered -> MaterialTheme.colorScheme.surface
        isCorrectOption -> extendedColors.successContainer
        isSelected -> extendedColors.wrongContainer
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    }

    val targetBorder = when {
        !hasAnswered -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
        isCorrectOption -> extendedColors.success
        isSelected -> extendedColors.wrong
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    }

    val targetText = when {
        !hasAnswered -> MaterialTheme.colorScheme.onSurface
        isCorrectOption -> extendedColors.onSuccessContainer
        isSelected -> extendedColors.onWrongContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
    }

    val containerColor by animateColorAsState(targetContainer, label = "optBg")
    val borderColor by animateColorAsState(targetBorder, label = "optBorder")
    val scale by animateFloatAsState(
        targetValue = when {
            hasAnswered && isCorrectOption -> 1.03f
            hasAnswered && isSelected && !isCorrectOption -> 0.97f
            else -> 1f
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "optScale"
    )

    Surface(
        modifier = modifier
            .height(98.dp)
            .scale(scale)
            .clip(RoundedCornerShape(24.dp))
            .clickable(enabled = !hasAnswered, onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        border = BorderStroke(2.5.dp, borderColor),
        tonalElevation = if (!hasAnswered) 3.dp else 0.dp
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.displayMedium,
                color = targetText
            )
        }
    }
}
