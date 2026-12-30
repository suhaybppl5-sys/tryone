package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DateUtil
import com.example.domain.DayStatus
import com.example.domain.ExperimentCatalog
import com.example.domain.HabitProgress
import com.example.ui.components.TryOnePrimaryButton
import com.example.ui.components.iconForKey
import com.example.ui.i18n.TryOneStrings
import com.example.ui.theme.TryOneBlack
import com.example.ui.theme.TryOneThemeDefaults
import com.example.ui.theme.TryOneWhite
import java.util.Calendar

/**
 * Full monthly Calendar Tab matching Screenshot 3.
 */
@Composable
fun CalendarTabScreen(
    progress: HabitProgress?,
    strings: TryOneStrings,
    onCheckInClick: () -> Unit,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = TryOneThemeDefaults.colors
    val todayEpoch = remember { DateUtil.todayEpochDay() }
    val todayParts = remember { DateUtil.partsFromEpochDay(todayEpoch) }

    var shownYear by remember { mutableIntStateOf(todayParts.year) }
    var shownMonth by remember { mutableIntStateOf(todayParts.monthIndex) }
    var selectedEpoch by remember { mutableLongStateOf(todayEpoch) }

    val daysInMonth = remember(shownYear, shownMonth) {
        val cal = Calendar.getInstance().apply {
            clear()
            set(shownYear, shownMonth, 1)
        }
        cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    val firstDayOffset = remember(shownYear, shownMonth) {
        val firstEpoch = DateUtil.toEpochDay(shownYear, shownMonth, 1)
        DateUtil.partsFromEpochDay(firstEpoch).dayOfWeekSaturdayFirst
    }

    val dayLookup = remember(progress?.days) {
        progress?.days?.associateBy { it.epochDay }.orEmpty()
    }

    val monthLabel = "${strings.monthNamesFull.getOrElse(shownMonth) { "" }} $shownYear"
    val accentReadable = if (ext.accent == ext.amberBadge && !ext.isDark) TryOneBlack else ext.accent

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
                text = strings.calendarTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = strings.calendarSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = ext.mutedText
            )

            Spacer(modifier = Modifier.height(18.dp))

            // White Monthly Calendar Card (Screenshot 3)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ext.cardBackground,
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = monthLabel,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                onClick = {
                                    if (shownMonth == 0) {
                                        shownMonth = 11
                                        shownYear -= 1
                                    } else {
                                        shownMonth -= 1
                                    }
                                },
                                shape = CircleShape,
                                color = ext.canvasBackground,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("calendar_month_prev")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                                        contentDescription = strings.previous,
                                        tint = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Surface(
                                onClick = {
                                    if (shownMonth == 11) {
                                        shownMonth = 0
                                        shownYear += 1
                                    } else {
                                        shownMonth += 1
                                    }
                                },
                                shape = CircleShape,
                                color = ext.canvasBackground,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("calendar_month_next")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                        contentDescription = strings.next,
                                        tint = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Weekday headers (Saturday-first matching calendar layout)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(5, 6, 0, 1, 2, 3, 4).forEach { dayIndex ->
                            val d = strings.weekdayShort.getOrElse(dayIndex) { "" }
                            Text(
                                text = d.take(3),
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.mutedText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val totalCells = List(firstDayOffset) { null } + (1..daysInMonth).toList()
                    val rows = totalCells.chunked(7)

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        rows.forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                week.forEach { dayOfMonth ->
                                    if (dayOfMonth == null) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    } else {
                                        val epoch = DateUtil.toEpochDay(shownYear, shownMonth, dayOfMonth)
                                        val cell = dayLookup[epoch]
                                        val isToday = epoch == todayEpoch
                                        val isSelected = epoch == selectedEpoch

                                        val bgColor = when {
                                            cell?.status == DayStatus.COMPLETED -> ext.accent
                                            cell?.status == DayStatus.UPCOMING -> if (ext.isDark) {
                                                Color.White.copy(alpha = 0.08f)
                                            } else {
                                                Color(0xFFF0EEF0)
                                            }
                                            cell?.isToday == true -> ext.accentTint
                                            else -> Color.Transparent
                                        }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(bgColor)
                                                .then(
                                                    when {
                                                        isSelected -> Modifier.border(
                                                            2.dp,
                                                            if (isToday) ext.accent else MaterialTheme.colorScheme.onBackground,
                                                            RoundedCornerShape(12.dp)
                                                        )
                                                        cell?.status == DayStatus.MISSED -> Modifier.border(
                                                            1.2.dp,
                                                            ext.borderSubtle,
                                                            RoundedCornerShape(12.dp)
                                                        )
                                                        isToday -> Modifier.border(
                                                            1.8.dp,
                                                            ext.accent,
                                                            RoundedCornerShape(12.dp)
                                                        )
                                                        else -> Modifier
                                                    }
                                                )
                                                .clickable { selectedEpoch = epoch },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            when (cell?.status) {
                                                DayStatus.COMPLETED -> Text(
                                                    text = dayOfMonth.toString(),
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = ext.onAccent
                                                )
                                                DayStatus.MISSED -> Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text(
                                                        text = dayOfMonth.toString(),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = ext.mutedText
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .size(4.dp)
                                                            .clip(CircleShape)
                                                            .background(ext.mutedText)
                                                    )
                                                }
                                                else -> Text(
                                                    text = dayOfMonth.toString(),
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium
                                                    ),
                                                    color = if (isToday) accentReadable else MaterialTheme.colorScheme.onBackground
                                                )
                                            }
                                        }
                                    }
                                }
                                repeat(7 - week.size) { Spacer(modifier = Modifier.weight(1f)) }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Legend matching Screenshot 3
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CalendarLegendChip(
                            label = strings.legendFollowed,
                            icon = {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(ext.accent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = null,
                                        tint = ext.onAccent,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        )
                        CalendarLegendChip(
                            label = strings.legendNotFollowed,
                            icon = {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .border(1.2.dp, ext.borderSubtle, RoundedCornerShape(5.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = null,
                                        tint = ext.mutedText,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        )
                        CalendarLegendChip(
                            label = strings.legendComingUp,
                            icon = {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(
                                            if (ext.isDark) Color.White.copy(alpha = 0.1f) else Color(0xFFECEAEE)
                                        )
                                )
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Selected Day / Active Experiment Card (Screenshot 3 bottom card)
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
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = strings.resultsNoHabitTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = strings.resultsNoHabitBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.mutedText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        TryOnePrimaryButton(
                            text = strings.chooseExperiment,
                            onClick = onExploreClick
                        )
                    }
                }
            } else {
                val selParts = DateUtil.partsFromEpochDay(selectedEpoch)
                val selDateText = "${strings.weekdayFull.getOrElse(selParts.dayOfWeekMondayFirst) { "" }}, " +
                    "${selParts.dayOfMonth} ${strings.monthNamesFull.getOrElse(selParts.monthIndex) { "" }}"
                val selCell = dayLookup[selectedEpoch]
                val groupColor = if (progress.habit.groupId == "custom") ext.accent else Color(progress.habit.accentHex)
                val group = ExperimentCatalog.groupById(progress.habit.groupId)

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ext.cardBackground,
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (ext.isDark) groupColor.copy(alpha = 0.22f) else group.softBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = iconForKey(progress.habit.iconKey),
                                    contentDescription = null,
                                    tint = groupColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = progress.habit.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (selCell != null) {
                                    Text(
                                        text = strings.dayOfTotal(selCell.dayNumber, progress.habit.durationDays),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.mutedText
                                    )
                                }
                            }
                        }

                        Text(
                            text = selDateText,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        val statusLabel = when {
                            selCell?.status == DayStatus.COMPLETED -> strings.statusCompleted
                            selCell?.status == DayStatus.MISSED -> strings.statusMissed
                            selectedEpoch == todayEpoch -> "${strings.todayLabel} · ${strings.notLoggedYet}"
                            selCell?.status == DayStatus.UPCOMING -> strings.statusUpcoming
                            else -> strings.statusUpcoming
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (selCell?.status) {
                                            DayStatus.COMPLETED -> ext.accent
                                            DayStatus.TODAY -> ext.accentTint
                                            else -> Color.Transparent
                                        }
                                    )
                                    .border(
                                        1.5.dp,
                                        if (selectedEpoch == todayEpoch || selCell?.status == DayStatus.COMPLETED) {
                                            ext.accent
                                        } else ext.borderSubtle,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selCell?.status == DayStatus.COMPLETED) {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = null,
                                        tint = ext.onAccent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                } else if (selCell?.status == DayStatus.MISSED) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = null,
                                        tint = ext.mutedText,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.mutedText
                            )
                        }

                        if (selectedEpoch == todayEpoch && !progress.isCycleFinished) {
                            TryOnePrimaryButton(
                                text = strings.checkInForToday,
                                onClick = onCheckInClick,
                                testTag = "calendar_checkin_button"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarLegendChip(
    label: String,
    icon: @Composable () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        icon()
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TryOneThemeDefaults.colors.mutedText,
            maxLines = 1
        )
    }
}
