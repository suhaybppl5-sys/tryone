package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.DateUtil
import com.example.data.HabitEntity
import com.example.data.HabitEntryEntity
import com.example.data.HabitRepository
import com.example.domain.AppPreferences
import com.example.domain.DayTrackerStyle
import com.example.ui.components.ActiveHabitHeroCard
import com.example.ui.components.MiniTrackerThumbnail
import com.example.ui.components.TryOneLogo
import com.example.ui.components.TryOneSecondaryButton
import com.example.ui.i18n.TryOneStrings
import com.example.ui.theme.AppAccentColor
import com.example.ui.theme.AppFontFamily
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.TryOneAmber
import com.example.ui.theme.TryOneBlack
import com.example.ui.theme.TryOnePink
import com.example.ui.theme.TryOneThemeDefaults
import com.example.ui.theme.TryOneWhite
import kotlin.math.roundToInt

/**
 * Appearance Screen matching Screenshot 9:
 * Live preview hero card + 2x2 Day tracker visual picker (Ring, Calendar, Path, Bars)
 * + Mode (Light/Dark) + Accent color + Font family + Font size + Reset appearance.
 */
@Composable
fun AppearanceScreen(
    preferences: AppPreferences,
    strings: TryOneStrings,
    onBack: () -> Unit,
    onSelectTrackerStyle: (DayTrackerStyle) -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSelectAccentColor: (AppAccentColor) -> Unit,
    onSelectFontFamily: (AppFontFamily) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onResetAppearance: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val ext = TryOneThemeDefaults.colors
    val accentReadable = if (ext.accent == ext.amberBadge && !ext.isDark) TryOneBlack else ext.accent
    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = ext.cardBackground,
            shape = RoundedCornerShape(24.dp),
            title = { Text(strings.resetDialogTitle, style = MaterialTheme.typography.titleLarge) },
            text = { Text(strings.resetDialogBody, style = MaterialTheme.typography.bodyMedium, color = ext.mutedText) },
            confirmButton = {
                TextButton(onClick = {
                    showResetDialog = false
                    onResetAppearance()
                }) {
                    Text(strings.btnReset, color = accentReadable, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(strings.btnCancel, color = ext.mutedText)
                }
            }
        )
    }

    // Build realistic sample preview matching Screenshot 9
    val sampleProgress = remember(strings.previewSampleHeading) {
        val today = DateUtil.todayEpochDay()
        val start = today - 8
        val habit = HabitEntity(
            id = 0L,
            title = strings.previewSampleHeading,
            durationDays = 14,
            startDateEpochDay = start,
            isActive = true,
            status = HabitEntity.STATUS_ACTIVE,
            iconKey = "walk"
        )
        val entries = mapOf(
            1 to HabitEntryEntity(0, 1, start, HabitEntryEntity.STATUS_COMPLETED, rating = 4),
            2 to HabitEntryEntity(0, 2, start + 1, HabitEntryEntity.STATUS_COMPLETED, rating = 5),
            3 to HabitEntryEntity(0, 3, start + 2, HabitEntryEntity.STATUS_MISSED),
            4 to HabitEntryEntity(0, 4, start + 3, HabitEntryEntity.STATUS_COMPLETED, rating = 4),
            5 to HabitEntryEntity(0, 5, start + 4, HabitEntryEntity.STATUS_MISSED),
            6 to HabitEntryEntity(0, 6, start + 5, HabitEntryEntity.STATUS_COMPLETED, rating = 5),
            7 to HabitEntryEntity(0, 7, start + 6, HabitEntryEntity.STATUS_COMPLETED, rating = 4),
            8 to HabitEntryEntity(0, 8, start + 7, HabitEntryEntity.STATUS_COMPLETED, rating = 5)
        )
        HabitRepository.buildProgress(habit, entries, today)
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
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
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
                        .testTag("appearance_back_button")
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
                    text = strings.appearanceTitle,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Live Hero Preview Card (Screenshot 9 top)
            ActiveHabitHeroCard(
                progress = sampleProgress,
                style = preferences.trackerStyle,
                baseColor = ext.accent,
                strings = strings,
                onCustomizeClick = {},
                onCheckInClick = {},
                onDayTap = {}
            )

            // 2x2 Day Tracker Visual Picker (Screenshot 9)
            Text(
                text = strings.sectionDayTracker,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            val trackerPairs = listOf(
                Triple(DayTrackerStyle.RING, strings.trackerRingTitle, strings.trackerRingDesc),
                Triple(DayTrackerStyle.CALENDAR, strings.trackerCalendarTitle, strings.trackerCalendarDesc),
                Triple(DayTrackerStyle.PATH, strings.trackerPathTitle, strings.trackerPathDesc),
                Triple(DayTrackerStyle.BARS, strings.trackerBarsTitle, strings.trackerBarsDesc)
            ).chunked(2)

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                trackerPairs.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        row.forEach { (style, title, desc) ->
                            val selected = preferences.trackerStyle == style
                            Surface(
                                onClick = { onSelectTrackerStyle(style) },
                                shape = RoundedCornerShape(18.dp),
                                color = if (selected) ext.accentTint else ext.cardBackground,
                                border = if (selected) {
                                    BorderStroke(2.dp, ext.accent)
                                } else {
                                    null
                                },
                                shadowElevation = 0.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tracker_option_${style.key}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        MiniTrackerThumbnail(
                                            style = style,
                                            accentColor = ext.accent,
                                            mutedColor = if (ext.isDark) Color(0xFF4B4246) else Color(0xFFD0CDD0)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onBackground,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = desc,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.mutedText,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Mode (Light / Dark)
            Text(
                text = strings.sectionMode,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ModePill(
                    label = strings.modeLight,
                    selected = preferences.themeMode == AppThemeMode.LIGHT,
                    onClick = { onSelectThemeMode(AppThemeMode.LIGHT) },
                    modifier = Modifier.weight(1f),
                    testTag = "theme_light_button"
                )
                ModePill(
                    label = strings.modeDark,
                    selected = preferences.themeMode == AppThemeMode.DARK,
                    onClick = { onSelectThemeMode(AppThemeMode.DARK) },
                    modifier = Modifier.weight(1f),
                    testTag = "theme_dark_button"
                )
            }

            // Accent Color
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ext.cardBackground,
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = strings.sectionAccent,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ColorSwatchChip(
                            label = strings.accentPink,
                            color = TryOnePink,
                            checkColor = TryOneWhite,
                            selected = preferences.accentColor == AppAccentColor.PINK,
                            onClick = { onSelectAccentColor(AppAccentColor.PINK) },
                            modifier = Modifier.weight(1f)
                        )
                        ColorSwatchChip(
                            label = strings.accentAmber,
                            color = TryOneAmber,
                            checkColor = TryOneBlack,
                            selected = preferences.accentColor == AppAccentColor.AMBER,
                            onClick = { onSelectAccentColor(AppAccentColor.AMBER) },
                            modifier = Modifier.weight(1f)
                        )
                        ColorSwatchChip(
                            label = strings.accentBlack,
                            color = if (ext.isDark) TryOneWhite else TryOneBlack,
                            checkColor = if (ext.isDark) TryOneBlack else TryOneWhite,
                            selected = preferences.accentColor == AppAccentColor.BLACK,
                            onClick = { onSelectAccentColor(AppAccentColor.BLACK) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TryOneLogo(isDarkBackground = ext.isDark, height = 16.dp)
                        Text(
                            text = strings.accentLogoNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.mutedText
                        )
                    }
                }
            }

            // Font Family
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ext.cardBackground,
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = strings.sectionFontFamily,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    val fonts = listOf(
                        AppFontFamily.POPPINS to strings.fontPoppins,
                        AppFontFamily.INTER to strings.fontInter,
                        AppFontFamily.NUNITO to strings.fontNunito,
                        AppFontFamily.DM_SANS to strings.fontDmSans,
                        AppFontFamily.SYSTEM to strings.fontSystem
                    )
                    fonts.forEach { (family, label) ->
                        val selected = preferences.fontFamily == family
                        Surface(
                            onClick = { onSelectFontFamily(family) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) ext.accent else ext.canvasBackground,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("font_option_${family.key}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    color = if (selected) ext.onAccent else MaterialTheme.colorScheme.onBackground
                                )
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = null,
                                        tint = ext.onAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = strings.fontSfProNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedText
                    )
                }
            }

            // Font Size + Live Preview
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ext.cardBackground,
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.sectionFontSize,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${(preferences.fontScale * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.titleSmall,
                            color = accentReadable
                        )
                    }
                    Slider(
                        value = preferences.fontScale,
                        onValueChange = onFontScaleChange,
                        valueRange = 0.85f..1.3f,
                        steps = 8,
                        colors = SliderDefaults.colors(
                            thumbColor = ext.accent,
                            activeTrackColor = ext.accent,
                            inactiveTrackColor = ext.borderSubtle
                        )
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ext.canvasBackground,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = strings.previewSampleHeading,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = strings.previewSampleBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.mutedText
                            )
                        }
                    }
                }
            }

            TryOneSecondaryButton(
                text = strings.resetAppearance,
                onClick = { showResetDialog = true },
                testTag = "reset_appearance_button"
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    val ext = TryOneThemeDefaults.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) ext.accent else ext.cardBackground,
        border = if (selected) null else BorderStroke(1.dp, ext.borderSubtle),
        modifier = modifier.testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) ext.onAccent else MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
private fun ColorSwatchChip(
    label: String,
    color: Color,
    checkColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = TryOneThemeDefaults.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = ext.canvasBackground,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) color else ext.borderSubtle),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        tint = checkColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )
        }
    }
}
