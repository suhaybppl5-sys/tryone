package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.HighlightOff
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DateUtil
import com.example.domain.DayCell
import com.example.domain.DayStatus
import com.example.domain.DayTrackerStyle
import com.example.domain.ExperimentCatalog
import com.example.domain.ExperimentTemplate
import com.example.domain.HabitProgress
import com.example.ui.components.ActiveHabitHeroCard
import com.example.ui.components.MoodRatingFace
import com.example.ui.components.TryOnePrimaryButton
import com.example.ui.components.heroGradientBrush
import com.example.ui.components.iconForKey
import com.example.ui.i18n.TryOneStrings
import com.example.ui.theme.StatusFollowedGreen
import com.example.ui.theme.StatusNeutralGray
import com.example.ui.theme.TryOneBlack
import com.example.ui.theme.TryOnePink
import com.example.ui.theme.TryOneThemeDefaults
import com.example.ui.theme.TryOneWhite
import java.util.Calendar
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    isLoading: Boolean,
    progress: HabitProgress?,
    trackerStyle: DayTrackerStyle,
    userName: String,
    strings: TryOneStrings,
    showCheckInSheet: Boolean,
    reviewedDay: DayCell?,
    onOpenSettings: () -> Unit,
    onAddHabitClick: () -> Unit,
    onOpenAppearance: () -> Unit,
    onChooseExperiment: () -> Unit,
    onStarterClick: (ExperimentTemplate) -> Unit,
    onCheckInClick: () -> Unit,
    onSubmitCheckIn: (followed: Boolean, rating: Int?) -> Unit,
    onDismissCheckInSheet: () -> Unit,
    onDayTap: (DayCell) -> Unit,
    onDismissReviewedDay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = TryOneThemeDefaults.colors
    val accentReadable = if (ext.accent == ext.amberBadge && !ext.isDark) TryOneBlack else ext.accent

    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val greetingBase = when {
        hour < 12 -> strings.goodMorning
        hour < 18 -> strings.goodAfternoon
        else -> strings.goodEvening
    }
    val greeting = if (userName.isNotBlank()) "$greetingBase,\n$userName" else greetingBase

    val todayParts = remember { DateUtil.partsFromEpochDay(DateUtil.todayEpochDay()) }
    val todayLabel = "${strings.weekdayFull.getOrElse(todayParts.dayOfWeekMondayFirst) { "" }}, " +
        "${todayParts.dayOfMonth} ${strings.monthNamesFull.getOrElse(todayParts.monthIndex) { "" }}"

    // Read-only day review dialog
    if (reviewedDay != null) {
        val statusText = when (reviewedDay.status) {
            DayStatus.COMPLETED -> strings.statusCompleted
            DayStatus.MISSED -> strings.statusMissed
            DayStatus.TODAY -> strings.todayLabel
            DayStatus.UPCOMING -> strings.statusUpcoming
        }
        AlertDialog(
            onDismissRequest = onDismissReviewedDay,
            containerColor = ext.cardBackground,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "${strings.dayWord} ${reviewedDay.dayNumber}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = DateUtil.formatFull(reviewedDay.epochDay, strings.monthNames),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.mutedText
                    )
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = accentReadable
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onDismissReviewedDay) {
                    Text(text = strings.close, color = accentReadable, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Check-In Modal Bottom Sheet
    if (showCheckInSheet && progress != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var selectedFollowed by remember(progress.todayStatus) {
            mutableStateOf(progress.todayStatus != DayStatus.MISSED)
        }
        var selectedRating by remember(progress.todayRating) {
            mutableIntStateOf(progress.todayRating ?: progress.habit.baselineRating.coerceIn(1, 5))
        }

        ModalBottomSheet(
            onDismissRequest = onDismissCheckInSheet,
            sheetState = sheetState,
            containerColor = ext.cardBackground,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = strings.checkInTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        onClick = { selectedFollowed = true },
                        shape = RoundedCornerShape(20.dp),
                        color = if (selectedFollowed) ext.accent else ext.canvasBackground,
                        border = if (selectedFollowed) null else BorderStroke(1.dp, ext.borderSubtle),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("checkin_followed_option")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 16.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                tint = if (selectedFollowed) ext.onAccent else MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.btnFollowed,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (selectedFollowed) ext.onAccent else MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        onClick = { selectedFollowed = false },
                        shape = RoundedCornerShape(18.dp),
                        color = if (!selectedFollowed) MaterialTheme.colorScheme.onBackground else ext.canvasBackground,
                        border = if (!selectedFollowed) null else BorderStroke(1.dp, ext.borderSubtle),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("checkin_missed_option")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 16.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = null,
                                tint = if (!selectedFollowed) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.btnNotFollowed,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (!selectedFollowed) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Text(
                    text = strings.howDidItFeel,
                    style = MaterialTheme.typography.titleSmall,
                    color = ext.mutedText
                )

                MoodRatingFace(rating = selectedRating, modifier = Modifier.size(60.dp))

                Slider(
                    value = selectedRating.toFloat(),
                    onValueChange = { selectedRating = it.roundToInt().coerceIn(1, 5) },
                    valueRange = 1f..5f,
                    steps = 3,
                    colors = SliderDefaults.colors(
                        thumbColor = ext.accent,
                        activeTrackColor = ext.accent,
                        inactiveTrackColor = ext.borderSubtle
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                TryOnePrimaryButton(
                    text = strings.saveCheckIn,
                    onClick = { onSubmitCheckIn(selectedFollowed, selectedRating) },
                    testTag = "checkin_save_button"
                )
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ext.canvasBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ext.accent)
            }
            return@Box
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 18.dp, bottom = 112.dp)
        ) {
            // Top Greeting Header + Settings gear icon (Screenshots 1, 4, 8)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 28.sp,
                            lineHeight = 32.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = todayLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = onAddHabitClick,
                        shape = RoundedCornerShape(16.dp),
                        color = ext.accent,
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("add_habit_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = strings.addHabit,
                                tint = ext.onAccent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenSettings,
                        shape = RoundedCornerShape(16.dp),
                        color = ext.cardBackground,
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("open_settings_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = strings.settingsTitle,
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (progress == null) {
                // Screenshot 1 Empty Hero Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(heroGradientBrush(TryOnePink))
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = size.width * 0.44f,
                            center = Offset(size.width * 0.92f, size.height * 0.1f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.06f),
                            radius = size.width * 0.30f,
                            center = Offset(size.width * 0.65f, -size.height * 0.08f)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 26.dp)
                    ) {
                        // White Toggle Mark matching TryOne Brand Guideline on Pink background
                        Canvas(modifier = Modifier.size(width = 76.dp, height = 44.dp)) {
                            val h = size.height
                            val w = size.width
                            drawRoundRect(
                                color = Color.White,
                                topLeft = Offset.Zero,
                                size = Size(w, h),
                                cornerRadius = CornerRadius(h / 2f, h / 2f)
                            )
                            val pad = h * 0.14f
                            val r = (h - pad * 2f) / 2f
                            drawCircle(
                                color = TryOnePink,
                                radius = r,
                                center = Offset(w - pad - r, h / 2f)
                            )
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        Text(
                            text = strings.heroEmptyTitle,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = TryOneWhite
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = strings.heroEmptySubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TryOneWhite.copy(alpha = 0.88f)
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        Surface(
                            onClick = onChooseExperiment,
                            shape = RoundedCornerShape(50),
                            color = TryOneWhite,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("choose_experiment_button")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Explore,
                                    contentDescription = null,
                                    tint = TryOnePink,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.chooseExperiment,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF8F0D4A),
                                    maxLines = 1
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            onClick = onAddHabitClick,
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("hero_add_own_habit_button")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = null,
                                    tint = TryOneWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.createYourOwn,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = TryOneWhite,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                Text(
                    text = strings.goodOnesToStart,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(14.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ExperimentCatalog.starterExperiments.forEach { exp ->
                        val group = ExperimentCatalog.groupById(exp.groupId)
                        Surface(
                            onClick = { onStarterClick(exp) },
                            shape = RoundedCornerShape(20.dp),
                            color = ext.cardBackground,
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("starter_card_${exp.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (ext.isDark) group.color.copy(alpha = 0.22f) else group.softBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = iconForKey(exp.iconKey),
                                        contentDescription = null,
                                        tint = group.color,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = exp.title(strings.language),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${strings.daysOption(exp.suggestedDays)} · ${group.title(strings.language)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.mutedText,
                                        maxLines = 1
                                    )
                                }

                                Icon(
                                    imageVector = Icons.Outlined.ChevronRight,
                                    contentDescription = null,
                                    tint = ext.mutedText,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                // Active Habit Hero Card (Screenshots 4 & 8)
                val heroColor = Color(progress.habit.accentHex)

                ActiveHabitHeroCard(
                    progress = progress,
                    style = trackerStyle,
                    baseColor = heroColor,
                    strings = strings,
                    onCustomizeClick = onOpenAppearance,
                    onCheckInClick = onCheckInClick,
                    onDayTap = onDayTap
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 3 Stat Cards underneath: Followed / Not followed / Left
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TodayMiniStatCard(
                        value = progress.completedCount.toString(),
                        label = strings.statFollowed,
                        icon = Icons.Outlined.CheckCircle,
                        iconTint = StatusFollowedGreen,
                        modifier = Modifier.weight(1f)
                    )
                    TodayMiniStatCard(
                        value = progress.missedCount.toString(),
                        label = strings.statNotFollowed,
                        icon = Icons.Outlined.HighlightOff,
                        iconTint = StatusNeutralGray,
                        modifier = Modifier.weight(1f)
                    )
                    TodayMiniStatCard(
                        value = progress.daysLeftCount.toString(),
                        label = strings.statLeft,
                        icon = Icons.Outlined.HourglassEmpty,
                        iconTint = heroColor,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun TodayMiniStatCard(
    value: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    val ext = TryOneThemeDefaults.colors
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ext.cardBackground,
        shadowElevation = 0.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = ext.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
