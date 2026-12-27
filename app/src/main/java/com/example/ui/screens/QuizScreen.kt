package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.QuizOption
import com.example.data.model.QuizQuestion
import com.example.data.model.QuizQuestionType
import com.example.ui.QuizSessionState
import com.example.ui.components.ReferenceBadge
import com.example.ui.theme.AntiqueGoldAccent
import com.example.ui.theme.ArabicVerseLarge
import com.example.ui.theme.ArabicVerseMedium
import com.example.ui.theme.ErrorTerracotta
import com.example.ui.theme.ErrorTerracottaLight
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessEmeraldLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    sessionState: QuizSessionState,
    onSelectAnswer: (String) -> Unit,
    onToggleTranslation: () -> Unit,
    onNextOrFinish: () -> Unit,
    onRetry: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                if (sessionState is QuizSessionState.Active) {
                    Text(
                        text = stringResource(
                            R.string.label_question_progress,
                            sessionState.currentIndex + 1,
                            sessionState.questions.size,
                        ),
                        style = MaterialTheme.typography.titleMedium,
                    )
                } else {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            },
            navigationIcon = {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier.testTag("quiz_exit_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.content_desc_back),
                    )
                }
            },
            actions = {
                if (sessionState is QuizSessionState.Active && sessionState.streak >= 2) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .background(
                                MaterialTheme.colorScheme.secondaryContainer,
                                RoundedCornerShape(999.dp),
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${sessionState.streak}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
            ),
        )

        when (sessionState) {
            QuizSessionState.Idle -> Unit
            is QuizSessionState.Loading -> {
                QuizLoadingContent(
                    completed = sessionState.completed,
                    total = sessionState.total,
                )
            }
            is QuizSessionState.Error -> {
                QuizErrorContent(
                    message = sessionState.message,
                    onRetry = onRetry,
                    onExit = onExit,
                )
            }
            is QuizSessionState.Active -> {
                val progress = (sessionState.currentIndex + if (sessionState.isAnswered) 1f else 0.25f) /
                    sessionState.questions.size.toFloat()

                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(999.dp)),
                )

                AnimatedContent(
                    targetState = sessionState.currentQuestion,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "question_transition",
                    modifier = Modifier.weight(1f),
                ) { question ->
                    ActiveQuestionContent(
                        question = question,
                        selectedOptionId = sessionState.selectedOptionId,
                        showTranslationHint = sessionState.showTranslationHint,
                        onSelectAnswer = onSelectAnswer,
                        onToggleTranslation = onToggleTranslation,
                    )
                }

                AnimatedVisibility(visible = sessionState.isAnswered) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Button(
                            onClick = onNextOrFinish,
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = PaddingValues(vertical = 16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .testTag("quiz_next_button"),
                        ) {
                            Text(
                                text = stringResource(
                                    if (sessionState.isLastQuestion) {
                                        R.string.action_finish_test
                                    } else {
                                        R.string.action_next_question
                                    },
                                ),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizLoadingContent(
    completed: Int,
    total: Int,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
    ) {
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.primary,
            strokeWidth = 3.5.dp,
            modifier = Modifier.size(52.dp),
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.loading_preparing_test),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (total > 0) {
            Text(
                text = "Loaded $completed of $total Juz (Uthmani + Sahih Int'l)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(14.dp))
            LinearProgressIndicator(
                progress = { (completed.toFloat() / total.toFloat()).coerceIn(0f, 1f) },
                color = AntiqueGoldAccent,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp)),
            )
        }
    }
}

@Composable
private fun QuizErrorContent(
    message: String,
    onRetry: () -> Unit,
    onExit: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
    ) {
        Icon(
            imageVector = Icons.Default.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(56.dp),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Unable to Prepare Test",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onRetry,
            modifier = Modifier.testTag("quiz_retry_button"),
        ) {
            Text(stringResource(R.string.action_retry))
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onExit) {
            Text(stringResource(R.string.action_back_home))
        }
    }
}

@Composable
private fun ActiveQuestionContent(
    question: QuizQuestion,
    selectedOptionId: String?,
    showTranslationHint: Boolean,
    onSelectAnswer: (String) -> Unit,
    onToggleTranslation: () -> Unit,
) {
    val isAnswered = selectedOptionId != null
    val optionLetters = listOf("A", "B", "C", "D")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Illuminated Prompt Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            tonalElevation = 2.dp,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.42f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ReferenceBadge(text = question.type.label)
                    ReferenceBadge(
                        text = if (isAnswered) question.referenceLabel else "Juz ${question.juzNumber}",
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                    )
                }

                Text(
                    text = question.promptInstruction,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = question.promptArabic,
                        style = ArabicVerseLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                    )
                }

                // Optional translation hint (hidden on TRANSLATION_MATCH until answered)
                if (question.promptEnglish.isNotBlank() && question.type != QuizQuestionType.TRANSLATION_MATCH) {
                    if (showTranslationHint || isAnswered) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "“${question.promptEnglish}”",
                                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                    if (!isAnswered) {
                        OutlinedButton(
                            onClick = onToggleTranslation,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .testTag("toggle_translation_hint"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Translate,
                                contentDescription = stringResource(R.string.content_desc_toggle_translation),
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (showTranslationHint) "Hide Translation" else "Show Translation Hint",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
            }
        }

        // Answer Options
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            question.options.forEachIndexed { idx, option ->
                val isSelected = selectedOptionId == option.id
                val isCorrectOption = option.id == question.correctOptionId

                QuizOptionCard(
                    letter = optionLetters.getOrElse(idx) { "${idx + 1}" },
                    option = option,
                    isAnswered = isAnswered,
                    isSelected = isSelected,
                    isCorrectOption = isCorrectOption,
                    onClick = { onSelectAnswer(option.id) },
                    modifier = Modifier.testTag("quiz_option_$idx"),
                )
            }
        }

        // Post-Answer Reference & Verse Explanation
        AnimatedVisibility(visible = isAnswered) {
            val userWasCorrect = selectedOptionId == question.correctOptionId
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (userWasCorrect) {
                    SuccessEmeraldLight.copy(alpha = 0.85f)
                } else {
                    ErrorTerracottaLight.copy(alpha = 0.85f)
                },
                border = BorderStroke(
                    1.dp,
                    if (userWasCorrect) SuccessEmerald else ErrorTerracotta,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = if (userWasCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                            contentDescription = null,
                            tint = if (userWasCorrect) SuccessEmerald else ErrorTerracotta,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = if (userWasCorrect) "Correct · Masha'Allah!" else "Not quite — review the verse:",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (userWasCorrect) SuccessEmerald else ErrorTerracotta,
                        )
                    }
                    Text(
                        text = question.referenceLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF1F2622),
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = question.explanationArabic,
                            style = ArabicVerseMedium,
                            color = Color(0xFF141816),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (question.explanationEnglish.isNotBlank()) {
                        Text(
                            text = question.explanationEnglish,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF2E3531),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun QuizOptionCard(
    letter: String,
    option: QuizOption,
    isAnswered: Boolean,
    isSelected: Boolean,
    isCorrectOption: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = when {
        !isAnswered -> MaterialTheme.colorScheme.surfaceContainerLowest
        isCorrectOption -> SuccessEmeraldLight
        isSelected && !isCorrectOption -> ErrorTerracottaLight
        else -> MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.7f)
    }
    val borderColor = when {
        !isAnswered -> MaterialTheme.colorScheme.outlineVariant
        isCorrectOption -> SuccessEmerald
        isSelected && !isCorrectOption -> ErrorTerracotta
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    }
    val badgeBg = when {
        !isAnswered -> MaterialTheme.colorScheme.surfaceContainerHighest
        isCorrectOption -> SuccessEmerald
        isSelected && !isCorrectOption -> ErrorTerracotta
        else -> MaterialTheme.colorScheme.surfaceContainerHighest
    }
    val badgeFg = when {
        isAnswered && (isCorrectOption || isSelected) -> Color.White
        else -> MaterialTheme.colorScheme.onSurface
    }
    val textColor = when {
        isAnswered && (isCorrectOption || isSelected) -> Color(0xFF141816)
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(if (isAnswered && (isCorrectOption || isSelected)) 2.dp else 1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = !isAnswered, onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .background(badgeBg, CircleShape),
            ) {
                if (isAnswered && isCorrectOption) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                } else if (isAnswered && isSelected) {
                    Icon(
                        imageVector = Icons.Default.Cancel,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                } else {
                    Text(
                        text = letter,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = badgeFg,
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (!option.arabicText.isNullOrBlank()) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = option.arabicText,
                            style = ArabicVerseMedium,
                            color = textColor,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                if (!option.englishText.isNullOrBlank()) {
                    Text(
                        text = option.englishText,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (option.arabicText == null) FontWeight.Medium else FontWeight.SemiBold,
                        ),
                        color = textColor,
                    )
                }
                if (!option.subtitle.isNullOrBlank()) {
                    Text(
                        text = option.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = textColor.copy(alpha = 0.72f),
                    )
                }
            }
        }
    }
}
