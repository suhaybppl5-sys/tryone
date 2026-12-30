package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.HabitEntity
import com.example.domain.HabitProgress
import com.example.domain.HistoricalHabitSummary
import com.example.ui.components.MoodRatingFace
import com.example.ui.components.TryOnePrimaryButton
import com.example.ui.components.TryOneSecondaryButton
import com.example.ui.i18n.TryOneStrings
import com.example.ui.theme.TryOneBlack
import com.example.ui.theme.TryOneThemeDefaults
import kotlin.math.roundToInt

@Composable
fun ResultsScreen(
    progress: HabitProgress?,
    history: List<HistoricalHabitSummary>,
    strings: TryOneStrings,
    onContinue: () -> Unit,
    onChangeHabit: () -> Unit,
    onStopHabitConfirmed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = TryOneThemeDefaults.colors
    val accentReadable = if (ext.accent == ext.amberBadge && !ext.isDark) TryOneBlack else ext.accent
    var showStopConfirm by rememberSaveable { mutableStateOf(false) }

    if (showStopConfirm) {
        AlertDialog(
            onDismissRequest = { showStopConfirm = false },
            containerColor = ext.cardBackground,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = strings.stopDialogTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            },
            text = {
                Text(
                    text = strings.stopDialogBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.mutedText
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showStopConfirm = false
                        onStopHabitConfirmed()
                    },
                    modifier = Modifier.testTag("confirm_stop_button")
                ) {
                    Text(text = strings.btnStop, color = accentReadable, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showStopConfirm = false },
                    modifier = Modifier.testTag("cancel_stop_button")
                ) {
                    Text(text = strings.btnCancel, color = ext.mutedText)
                }
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ext.canvasBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 18.dp, bottom = 112.dp)
        ) {
            Text(
                text = strings.resultsTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(18.dp))

            if (progress == null) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ext.cardBackground,
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = strings.resultsNoHabitTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = strings.resultsNoHabitBody,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.mutedText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TryOnePrimaryButton(
                            text = strings.chooseExperiment,
                            onClick = onChangeHabit,
                            testTag = "results_start_habit_button"
                        )
                    }
                }
            } else {
                // Hero stats card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ext.cardBackground,
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "${progress.completedCount}/${progress.elapsedDaysCount}",
                            style = MaterialTheme.typography.displayLarge,
                            color = accentReadable,
                            modifier = Modifier.testTag("results_hero_fraction")
                        )

                        Text(
                            text = strings.resultsSummary(progress.missedCount),
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.mutedText,
                            modifier = Modifier.testTag("results_summary_text")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = progress.habit.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${progress.completionPercentage}%",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = accentReadable,
                                modifier = Modifier.testTag("results_percentage_text")
                            )
                        }

                        LinearProgressIndicator(
                            progress = {
                                (progress.completedCount.toFloat() / progress.habit.durationDays.coerceAtLeast(1))
                                    .coerceIn(0f, 1f)
                            },
                            color = ext.accent,
                            trackColor = ext.canvasBackground,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatColumn(strings.statFollowed, progress.completedCount.toString(), accentReadable)
                            StatColumn(strings.statNotFollowed, progress.missedCount.toString(), MaterialTheme.colorScheme.onBackground)
                            StatColumn(strings.statProgress, "${progress.completedCount}/${progress.habit.durationDays}", MaterialTheme.colorScheme.onBackground)
                        }
                    }
                }

                // Baseline vs Average rating card
                if (progress.averageRating != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = ext.cardBackground,
                        shadowElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = strings.ratingComparison,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    MoodRatingFace(rating = progress.habit.baselineRating)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "${progress.habit.baselineRating}/5",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(strings.baselineLabel, style = MaterialTheme.typography.labelSmall, color = ext.mutedText)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    val avg = progress.averageRating
                                    MoodRatingFace(rating = avg.roundToInt().coerceIn(1, 5))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = String.format("%.1f/5", avg),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = accentReadable
                                    )
                                    Text(strings.averageLabel, style = MaterialTheme.typography.labelSmall, color = ext.mutedText)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Exact Brand Guideline action buttons: Sii wad / Beddel / Jooji
                TryOnePrimaryButton(
                    text = strings.btnContinue,
                    onClick = onContinue,
                    testTag = "results_continue_button"
                )
                Spacer(modifier = Modifier.height(10.dp))
                TryOneSecondaryButton(
                    text = strings.btnChange,
                    onClick = onChangeHabit,
                    testTag = "results_change_button"
                )
                Spacer(modifier = Modifier.height(10.dp))
                TryOneSecondaryButton(
                    text = strings.btnStop,
                    onClick = { showStopConfirm = true },
                    testTag = "results_stop_button"
                )
            }

            if (history.isNotEmpty()) {
                Spacer(modifier = Modifier.height(28.dp))
                Text(
                    text = strings.historyTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    history.forEach { item ->
                        val statusLabel = when (item.habit.status) {
                            HabitEntity.STATUS_STOPPED -> strings.statusStopped
                            HabitEntity.STATUS_REPLACED -> strings.statusReplaced
                            HabitEntity.STATUS_FINISHED -> strings.statusFinished
                            else -> strings.statusActive
                        }
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = ext.cardBackground,
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("history_item_${item.habit.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.habit.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$statusLabel · ${strings.daysOption(item.habit.durationDays)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.mutedText,
                                        maxLines = 1
                                    )
                                }
                                Text(
                                    text = "${item.completedCount}/${item.habit.durationDays}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = accentReadable
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatColumn(
    label: String,
    value: String,
    accentColor: androidx.compose.ui.graphics.Color
) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = accentColor,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TryOneThemeDefaults.colors.mutedText,
            maxLines = 1
        )
    }
}
