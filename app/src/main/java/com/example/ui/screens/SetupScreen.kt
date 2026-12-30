package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.ExperimentCatalog
import com.example.ui.components.MoodRatingFace
import com.example.ui.components.TryOnePrimaryButton
import com.example.ui.components.iconForKey
import com.example.ui.i18n.TryOneStrings
import com.example.ui.theme.TryOneThemeDefaults
import com.example.ui.theme.TryOneWhite
import kotlin.math.roundToInt

/**
 * Setup Screen matching Screenshot 5 ("How are things now?" + Mood face slider + Length selector + Start CTA).
 */
@Composable
fun SetupScreen(
    experimentId: String,
    initialDays: Int,
    strings: TryOneStrings,
    onBack: () -> Unit,
    onStartExperiment: (durationDays: Int, baselineRating: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val ext = TryOneThemeDefaults.colors
    val exp = remember(experimentId) {
        ExperimentCatalog.experimentById(experimentId) ?: ExperimentCatalog.experiments.first()
    }
    val group = remember(exp.groupId) { ExperimentCatalog.groupById(exp.groupId) }

    var rating by rememberSaveable { mutableIntStateOf(3) }
    var selectedDays by rememberSaveable { mutableIntStateOf(initialDays) }
    var showCustomDialog by rememberSaveable { mutableStateOf(false) }

    if (showCustomDialog) {
        CustomDaysDialog(
            initialDays = selectedDays,
            strings = strings,
            accentColor = ext.accent,
            onDismiss = { showCustomDialog = false },
            onConfirm = {
                selectedDays = it
                showCustomDialog = false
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
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = ext.cardBackground,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("setup_back_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = strings.back,
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Text(
                    text = strings.setupTitle,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(group.color),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = iconForKey(exp.iconKey),
                        contentDescription = null,
                        tint = TryOneWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    text = exp.title(strings.language),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // "How are things now?" card with mood face and slider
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
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.howAreThingsNow,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${group.title(strings.language)}. ${strings.compareAtEndHint}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    MoodRatingFace(rating = rating, modifier = Modifier.size(84.dp))

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = strings.slideToChoose,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Slider(
                        value = rating.toFloat(),
                        onValueChange = { rating = it.roundToInt().coerceIn(1, 5) },
                        valueRange = 1f..5f,
                        steps = 3,
                        colors = SliderDefaults.colors(
                            thumbColor = ext.accent,
                            activeTrackColor = ext.accent,
                            inactiveTrackColor = ext.borderSubtle
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_mood_slider")
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = strings.lengthLabel,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(12.dp))

            DurationPickerGrid(
                presets = listOf(3, 7, 10, 14, 21, 30),
                suggestedDays = exp.suggestedDays,
                selectedDays = selectedDays,
                accentColor = ext.accent,
                strings = strings,
                onSelectDays = { selectedDays = it },
                onOpenCustom = { showCustomDialog = true }
            )

            Spacer(modifier = Modifier.height(28.dp))

            TryOnePrimaryButton(
                text = strings.startExperiment,
                onClick = { onStartExperiment(selectedDays, rating) },
                testTag = "setup_start_experiment_button"
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
