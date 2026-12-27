package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.JuzCatalog
import com.example.data.model.QuizAnswerRecord
import com.example.data.model.QuizResultSummary
import com.example.ui.components.ManuscriptDivider
import com.example.ui.components.ReferenceBadge
import com.example.ui.components.ScoreProgressRing
import com.example.ui.theme.AntiqueGoldAccent
import com.example.ui.theme.ArabicVerseMedium
import com.example.ui.theme.ErrorTerracotta
import com.example.ui.theme.HeroDarkOverlay
import com.example.ui.theme.SuccessEmerald

@Composable
fun ResultsScreen(
    result: QuizResultSummary,
    onRetakeMissed: () -> Unit,
    onNewTest: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val missedCount = result.totalQuestions - result.correctCount
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_results_banner)
    } else {
        null
    }

    val titleMessage = when {
        result.percentage >= 90 -> "Excellent Mastery!"
        result.percentage >= 70 -> "Strong Recitation!"
        result.percentage >= 50 -> "Good Progress!"
        else -> "Keep Reviewing!"
    }
    val subMessage = when {
        result.percentage >= 90 -> "Masha'Allah — your memorization of these Juz is glowing."
        result.percentage >= 70 -> "Review the few missed verses below to strengthen retention."
        else -> "Practice the missed ayahs and try again to build steady mastery."
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = HeroDarkOverlay,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, AntiqueGoldAccent.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 11f),
                ) {
                    AsyncImage(
                        model = R.drawable.img_results_banner,
                        contentDescription = stringResource(R.string.content_desc_results_banner),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize(),
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        HeroDarkOverlay.copy(alpha = 0.45f),
                                        HeroDarkOverlay.copy(alpha = 0.72f),
                                    ),
                                ),
                            ),
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                    ) {
                        ScoreProgressRing(
                            percentage = result.percentage,
                            correctCount = result.correctCount,
                            totalCount = result.totalQuestions,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = titleMessage,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = subMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.86f),
                        )
                    }
                }
            }
        }

        // Stat Row
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                SummaryStatCard(
                    label = "Scope",
                    value = JuzCatalog.formatJuzSelection(result.selectedJuz),
                    modifier = Modifier.weight(1.3f),
                )
                SummaryStatCard(
                    label = "Mode",
                    value = result.difficulty.label,
                    modifier = Modifier.weight(0.85f),
                )
                SummaryStatCard(
                    label = "Time",
                    value = formatDuration(result.durationSeconds),
                    modifier = Modifier.weight(0.85f),
                )
            }
        }

        // Action Buttons
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (missedCount > 0) {
                    Button(
                        onClick = onRetakeMissed,
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("retake_missed_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Replay,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("${stringResource(R.string.action_retake_missed)} ($missedCount)")
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Button(
                        onClick = onNewTest,
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("results_new_test_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_new_test))
                    }
                    OutlinedButton(
                        onClick = onBackHome,
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("results_back_home_button"),
                    ) {
                        Text(stringResource(R.string.action_back_home))
                    }
                }
            }
        }

        item {
            ManuscriptDivider(modifier = Modifier.padding(top = 6.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Question Review (${result.records.size})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        itemsIndexed(result.records) { idx, rec ->
            ReviewRecordCard(index = idx + 1, record = rec)
        }

        item {
            TextButton(
                onClick = onBackHome,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Return to 30 Juz")
            }
        }
    }
}

@Composable
private fun SummaryStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ReviewRecordCard(
    index: Int,
    record: QuizAnswerRecord,
) {
    val q = record.question
    val accent = if (record.isCorrect) SuccessEmerald else ErrorTerracotta

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = if (record.isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Q$index · ${q.type.label}",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                    modifier = Modifier.weight(1f),
                )
                ReferenceBadge(text = "Juz ${q.juzNumber}")
            }

            Text(
                text = q.referenceLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = q.explanationArabic,
                    style = ArabicVerseMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (q.explanationEnglish.isNotBlank()) {
                Text(
                    text = q.explanationEnglish,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

fun formatDuration(totalSeconds: Int): String {
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return if (mins > 0) "${mins}m ${secs}s" else "${secs}s"
}
