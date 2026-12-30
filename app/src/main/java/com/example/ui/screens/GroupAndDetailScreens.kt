package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.ExperimentCatalog
import com.example.domain.ExperimentTemplate
import com.example.ui.components.heroGradientBrush
import com.example.ui.components.iconForKey
import com.example.ui.i18n.TryOneStrings
import com.example.ui.theme.TryOneThemeDefaults
import com.example.ui.theme.TryOneWhite

/**
 * Group Experiments List matching Screenshot 7 (e.g., Sleep).
 */
@Composable
fun GroupListScreen(
    groupId: String,
    strings: TryOneStrings,
    onBack: () -> Unit,
    onExperimentClick: (ExperimentTemplate) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val ext = TryOneThemeDefaults.colors
    val group = remember(groupId) { ExperimentCatalog.groupById(groupId) }
    val items = remember(groupId) { ExperimentCatalog.experimentsForGroup(groupId) }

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
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = ext.cardBackground,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("group_back_button")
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

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(group.color),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = iconForKey(group.iconKey),
                        contentDescription = null,
                        tint = TryOneWhite,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Column {
                    Text(
                        text = group.title(strings.language),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = group.tagline(strings.language),
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items.forEach { exp ->
                    ExperimentListCard(
                        exp = exp,
                        groupColor = group.color,
                        groupSoftBg = if (ext.isDark) group.color.copy(alpha = 0.22f) else group.softBg,
                        strings = strings,
                        onClick = { onExperimentClick(exp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * Experiment Detail Screen matching Screenshot 6.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExperimentDetailScreen(
    experimentId: String,
    strings: TryOneStrings,
    onBack: () -> Unit,
    onTryItClick: (selectedDays: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val ext = TryOneThemeDefaults.colors
    val exp = remember(experimentId) {
        ExperimentCatalog.experimentById(experimentId) ?: ExperimentCatalog.experiments.first()
    }
    val group = remember(exp.groupId) { ExperimentCatalog.groupById(exp.groupId) }
    var selectedDays by rememberSaveable(exp.id) { mutableIntStateOf(exp.suggestedDays) }
    var showCustomDialog by rememberSaveable { mutableStateOf(false) }

    if (showCustomDialog) {
        CustomDaysDialog(
            initialDays = selectedDays,
            strings = strings,
            accentColor = group.color,
            onDismiss = { showCustomDialog = false },
            onConfirm = { days ->
                selectedDays = days
                showCustomDialog = false
            }
        )
    }

    val presetDays = listOf(3, 7, 10, 14, 21, 30)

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
                .padding(bottom = 28.dp)
        ) {
            // Colored header card matching Screenshot 6
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(heroGradientBrush(group.color))
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Column {
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.22f),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("detail_back_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = strings.back,
                                tint = TryOneWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Icon(
                        imageVector = iconForKey(exp.iconKey),
                        contentDescription = null,
                        tint = TryOneWhite,
                        modifier = Modifier.size(48.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = group.title(strings.language),
                        style = MaterialTheme.typography.labelLarge,
                        color = TryOneWhite.copy(alpha = 0.85f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = exp.title(strings.language),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TryOneWhite
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = exp.description(strings.language),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                InfoStepCard(
                    icon = Icons.Outlined.Checklist,
                    label = strings.whatToDo,
                    value = exp.action(strings.language),
                    tint = group.color,
                    softBg = if (ext.isDark) group.color.copy(alpha = 0.22f) else group.softBg
                )

                InfoStepCard(
                    icon = Icons.AutoMirrored.Outlined.TrendingUp,
                    label = strings.whatYouRate,
                    value = group.title(strings.language),
                    tint = group.color,
                    softBg = if (ext.isDark) group.color.copy(alpha = 0.22f) else group.softBg
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = strings.howManyDays,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                DurationPickerGrid(
                    presets = presetDays,
                    suggestedDays = exp.suggestedDays,
                    selectedDays = selectedDays,
                    accentColor = group.color,
                    strings = strings,
                    onSelectDays = { selectedDays = it },
                    onOpenCustom = { showCustomDialog = true }
                )

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    onClick = { onTryItClick(selectedDays) },
                    shape = RoundedCornerShape(50),
                    color = ext.accent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("detail_try_it_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = null,
                            tint = ext.onAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.tryIt,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = ext.onAccent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoStepCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    tint: Color,
    softBg: Color
) {
    val ext = TryOneThemeDefaults.colors
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ext.cardBackground,
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(softBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = label, style = MaterialTheme.typography.labelSmall, color = ext.mutedText)
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DurationPickerGrid(
    presets: List<Int>,
    suggestedDays: Int?,
    selectedDays: Int,
    accentColor: Color,
    strings: TryOneStrings,
    onSelectDays: (Int) -> Unit,
    onOpenCustom: () -> Unit
) {
    val ext = TryOneThemeDefaults.colors
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        presets.forEach { d ->
            val isSelected = selectedDays == d
            val isSuggested = suggestedDays == d
            Surface(
                onClick = { onSelectDays(d) },
                shape = RoundedCornerShape(18.dp),
                color = when {
                    isSelected -> accentColor
                    isSuggested -> ext.blushSurface
                    else -> ext.cardBackground
                },
                border = if (isSelected) null else BorderStroke(1.dp, ext.borderSubtle),
                modifier = Modifier
                    .widthIn(min = 74.dp)
                    .testTag("duration_pill_$d")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = d.toString(),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isSelected) TryOneWhite else MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (isSuggested) strings.suggested else strings.daysUnit,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) TryOneWhite.copy(alpha = 0.9f) else ext.mutedText,
                        maxLines = 1
                    )
                }
            }
        }

        // Custom days chip
        val isCustom = selectedDays !in presets
        Surface(
            onClick = onOpenCustom,
            shape = RoundedCornerShape(18.dp),
            color = if (isCustom) accentColor else ext.cardBackground,
            border = if (isCustom) null else BorderStroke(1.dp, ext.borderSubtle),
            modifier = Modifier
                .widthIn(min = 64.dp)
                .testTag("duration_custom_button")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (isCustom) {
                    Text(
                        text = selectedDays.toString(),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TryOneWhite
                    )
                    Text(
                        text = strings.daysUnit,
                        style = MaterialTheme.typography.labelSmall,
                        color = TryOneWhite.copy(alpha = 0.9f)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = strings.customDays,
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CustomDaysDialog(
    initialDays: Int,
    strings: TryOneStrings,
    accentColor: Color,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val ext = TryOneThemeDefaults.colors
    var text by remember { mutableStateOf(initialDays.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.cardBackground,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(text = strings.howManyDays, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { if (it.length <= 3 && it.all(Char::isDigit)) text = it },
                singleLine = true,
                placeholder = { Text("1 - 365") },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = {
                val parsed = text.toIntOrNull()?.coerceIn(1, 365) ?: initialDays
                onConfirm(parsed)
            }) {
                Text(text = strings.save, color = accentColor, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = strings.btnCancel, color = ext.mutedText)
            }
        }
    )
}
