package com.example.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DateUtil
import com.example.domain.DayCell
import com.example.domain.DayStatus
import com.example.domain.DayTrackerStyle
import com.example.domain.HabitProgress
import com.example.ui.i18n.TryOneStrings
import com.example.ui.theme.TryOnePink
import com.example.ui.theme.TryOneWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun heroGradientBrush(baseColor: Color): Brush {
    val deep = lerp(baseColor, Color.Black, 0.16f)
    val bright = lerp(baseColor, Color.White, 0.04f)
    return Brush.linearGradient(
        colors = listOf(bright, baseColor, deep)
    )
}

/**
 * Rich hero gradient card displaying the active experiment using the selected Day Tracker style
 * (Ring, Calendar, Path, or Bars) matching Screenshots 4, 8, and 9.
 */
@Composable
fun ActiveHabitHeroCard(
    progress: HabitProgress,
    style: DayTrackerStyle,
    baseColor: Color,
    strings: TryOneStrings,
    onCustomizeClick: () -> Unit,
    onCheckInClick: () -> Unit,
    onDayTap: (DayCell) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(heroGradientBrush(baseColor))
    ) {
        // Subtle decorative translucent circles in top-right (matching screenshots)
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.07f),
                radius = size.width * 0.42f,
                center = Offset(size.width * 0.92f, size.height * 0.08f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = size.width * 0.28f,
                center = Offset(size.width * 0.65f, -size.height * 0.06f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top header row: icon tile + title + tune shortcut
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = iconForKey(progress.habit.iconKey),
                        contentDescription = null,
                        tint = TryOneWhite,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Text(
                    text = progress.habit.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TryOneWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("active_habit_title")
                )

                Surface(
                    onClick = onCustomizeClick,
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.18f),
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("hero_customize_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = strings.appearanceTitle,
                            tint = TryOneWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            when (style) {
                DayTrackerStyle.RING -> RingTrackerBody(progress = progress, strings = strings)
                DayTrackerStyle.CALENDAR -> HeroCalendarTrackerBody(
                    progress = progress,
                    baseColor = baseColor,
                    strings = strings,
                    onDayTap = onDayTap
                )
                DayTrackerStyle.PATH -> PathTrackerBody(progress = progress, strings = strings, onDayTap = onDayTap)
                DayTrackerStyle.BARS -> BarsTrackerBody(progress = progress, strings = strings, onDayTap = onDayTap)
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Full-width crisp white rounded Check-in CTA inside the hero card
            val ctaTint = lerp(baseColor, Color.Black, 0.2f)
            Surface(
                onClick = onCheckInClick,
                shape = RoundedCornerShape(16.dp),
                color = TryOneWhite,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("check_in_today_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        tint = ctaTint,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (progress.isCycleFinished) {
                            strings.cycleCompletedAction
                        } else when (progress.todayStatus) {
                            DayStatus.COMPLETED -> strings.checkedInFollowed
                            DayStatus.MISSED -> strings.checkedInNotFollowed
                            else -> strings.checkInForToday
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = ctaTint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun RingTrackerBody(
    progress: HabitProgress,
    strings: TryOneStrings
) {
    Box(
        modifier = Modifier
            .size(196.dp)
            .testTag("tracker_ring_view"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val total = progress.days.size.coerceAtLeast(1)
            val strokeWidth = 18.dp.toPx()
            val gapDeg = if (total > 20) 3.2f else if (total > 10) 4.5f else 6f
            val sweepPerDay = (360f / total) - gapDeg
            val inset = strokeWidth / 2f + 2.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)

            progress.days.forEachIndexed { index, day ->
                val startAngle = -90f + index * (360f / total) + gapDeg / 2f
                val color = when (day.status) {
                    DayStatus.COMPLETED -> Color.White
                    DayStatus.MISSED -> Color.White.copy(alpha = 0.26f)
                    DayStatus.TODAY -> Color.White.copy(alpha = 0.62f)
                    DayStatus.UPCOMING -> Color.White.copy(alpha = 0.16f)
                }
                drawArc(
                    color = color,
                    startAngle = startAngle,
                    sweepAngle = sweepPerDay.coerceAtLeast(2f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = strings.dayWord,
                style = MaterialTheme.typography.bodySmall,
                color = TryOneWhite.copy(alpha = 0.85f)
            )
            Text(
                text = progress.currentDayNumber.toString(),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 52.sp,
                    lineHeight = 56.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = TryOneWhite,
                modifier = Modifier.testTag("habit_day_counter")
            )
            Text(
                text = strings.dayOfFormat(progress.habit.durationDays),
                style = MaterialTheme.typography.bodySmall,
                color = TryOneWhite.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun HeroCalendarTrackerBody(
    progress: HabitProgress,
    baseColor: Color,
    strings: TryOneStrings,
    onDayTap: (DayCell) -> Unit
) {
    val satFirstOrder = listOf(5, 6, 0, 1, 2, 3, 4)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tracker_calendar_view")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
        ) {
            Text(
                text = progress.currentDayNumber.toString(),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 48.sp,
                    lineHeight = 46.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = TryOneWhite,
                modifier = Modifier.testTag("habit_day_counter")
            )
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = strings.dayWord.lowercase(),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = TryOneWhite.copy(alpha = 0.82f)
                )
                Text(
                    text = strings.dayOfFormat(progress.habit.durationDays),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = TryOneWhite.copy(alpha = 0.82f)
                )
            }
        }

        // Weekday headers (Saturday-first matching calendar layout)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            satFirstOrder.forEach { dayIndex ->
                val dayName = strings.weekdayShort.getOrElse(dayIndex) { "" }
                Text(
                    text = dayName.take(3),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = TryOneWhite.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        val firstOffset = progress.days.firstOrNull()?.let {
            DateUtil.partsFromEpochDay(it.epochDay).dayOfWeekSaturdayFirst
        } ?: 0
        val padded: List<DayCell?> = List(firstOffset) { null } + progress.days
        val rows = padded.chunked(7)

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            rows.forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    week.forEach { cell ->
                        if (cell == null) {
                            Spacer(modifier = Modifier.weight(1f))
                        } else {
                            val dateNum = DateUtil.partsFromEpochDay(cell.epochDay).dayOfMonth
                            val bg = when (cell.status) {
                                DayStatus.COMPLETED -> TryOneWhite
                                DayStatus.MISSED -> Color.White.copy(alpha = 0.12f)
                                DayStatus.TODAY -> Color.White.copy(alpha = 0.22f)
                                DayStatus.UPCOMING -> Color.White.copy(alpha = 0.16f)
                            }
                            val tileShape = RoundedCornerShape(12.dp)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(tileShape)
                                    .background(bg)
                                    .then(
                                        when {
                                            cell.isToday && cell.status != DayStatus.COMPLETED ->
                                                Modifier.border(2.dp, TryOneWhite, tileShape)
                                            cell.status == DayStatus.MISSED ->
                                                Modifier.border(1.dp, Color.White.copy(alpha = 0.50f), tileShape)
                                            else -> Modifier
                                        }
                                    )
                                    .clickable { onDayTap(cell) },
                                contentAlignment = Alignment.Center
                            ) {
                                when (cell.status) {
                                    DayStatus.COMPLETED -> Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = strings.statusCompleted,
                                        tint = baseColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    DayStatus.MISSED -> Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = strings.statusMissed,
                                        tint = TryOneWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    else -> Text(
                                        text = dateNum.toString(),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontSize = 13.sp,
                                            fontWeight = if (cell.isToday) FontWeight.Bold else FontWeight.SemiBold
                                        ),
                                        color = if (cell.isToday) TryOneWhite else TryOneWhite.copy(alpha = 0.90f),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                    repeat(7 - week.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun PathTrackerBody(
    progress: HabitProgress,
    strings: TryOneStrings,
    onDayTap: (DayCell) -> Unit
) {
    val rows = progress.days.chunked(5)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tracker_path_view"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "${strings.dayWord} ${progress.currentDayNumber} ${strings.dayOfFormat(progress.habit.durationDays)}",
            style = MaterialTheme.typography.titleSmall,
            color = TryOneWhite.copy(alpha = 0.9f),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .testTag("habit_day_counter")
        )

        rows.forEachIndexed { rowIndex, rowItems ->
            val ordered = if (rowIndex % 2 == 1) rowItems.reversed() else rowItems
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .height(4.dp)
                ) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.25f),
                        start = Offset(0f, size.height / 2f),
                        end = Offset(size.width, size.height / 2f),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ordered.forEach { day ->
                        val isLast = day.dayNumber == progress.habit.durationDays
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    when (day.status) {
                                        DayStatus.COMPLETED -> TryOneWhite
                                        DayStatus.TODAY -> Color.White.copy(alpha = 0.3f)
                                        DayStatus.MISSED -> Color.White.copy(alpha = 0.16f)
                                        DayStatus.UPCOMING -> Color.White.copy(alpha = 0.18f)
                                    }
                                )
                                .then(
                                    if (day.isToday) Modifier.border(2.dp, TryOneWhite, CircleShape) else Modifier
                                )
                                .clickable { onDayTap(day) },
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                day.status == DayStatus.COMPLETED -> Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = null,
                                    tint = TryOnePink,
                                    modifier = Modifier.size(16.dp)
                                )
                                day.status == DayStatus.MISSED -> Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = null,
                                    tint = TryOneWhite,
                                    modifier = Modifier.size(14.dp)
                                )
                                isLast -> Icon(
                                    imageVector = Icons.Outlined.Flag,
                                    contentDescription = null,
                                    tint = TryOneWhite,
                                    modifier = Modifier.size(15.dp)
                                )
                                else -> Text(
                                    text = day.dayNumber.toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TryOneWhite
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
private fun BarsTrackerBody(
    progress: HabitProgress,
    strings: TryOneStrings,
    onDayTap: (DayCell) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tracker_bars_view"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "${strings.dayWord} ${progress.currentDayNumber} ${strings.dayOfFormat(progress.habit.durationDays)}",
            style = MaterialTheme.typography.titleSmall,
            color = TryOneWhite.copy(alpha = 0.9f),
            modifier = Modifier
                .padding(bottom = 14.dp)
                .testTag("habit_day_counter")
        )

        val shownDays = if (progress.days.size > 21) progress.days.takeLast(21) else progress.days
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            shownDays.forEach { day ->
                val heightFraction = when (day.status) {
                    DayStatus.COMPLETED -> {
                        val r = day.rating ?: 4
                        (0.45f + (r / 5f) * 0.55f).coerceIn(0.45f, 1.0f)
                    }
                    DayStatus.TODAY -> 0.55f
                    DayStatus.MISSED -> 0.22f
                    DayStatus.UPCOMING -> 0.16f
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height((112f * heightFraction).dp)
                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                        .background(
                            when (day.status) {
                                DayStatus.COMPLETED -> TryOneWhite
                                DayStatus.TODAY -> Color.White.copy(alpha = 0.45f)
                                DayStatus.MISSED -> Color.White.copy(alpha = 0.22f)
                                DayStatus.UPCOMING -> Color.White.copy(alpha = 0.14f)
                            }
                        )
                        .then(
                            if (day.isToday) {
                                Modifier.border(
                                    1.5.dp,
                                    TryOneWhite,
                                    RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
                                )
                            } else Modifier
                        )
                        .clickable { onDayTap(day) }
                )
            }
        }
    }
}

/**
 * Miniature graphic thumbnails for the 2x2 Appearance "Day tracker" picker (Screenshot 9).
 */
@Composable
fun MiniTrackerThumbnail(
    style: DayTrackerStyle,
    accentColor: Color,
    mutedColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(width = 88.dp, height = 56.dp)) {
        when (style) {
            DayTrackerStyle.RING -> {
                val r = size.minDimension * 0.43f
                val stroke = 7.dp.toPx()
                val topLeft = Offset(size.width / 2f - r, size.height / 2f - r)
                val arcSize = Size(r * 2f, r * 2f)
                val segs = 10
                val sweep = (360f / segs) - 6f
                repeat(segs) { i ->
                    drawArc(
                        color = if (i < 6) accentColor else mutedColor,
                        startAngle = -90f + i * (360f / segs),
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Butt)
                    )
                }
            }
            DayTrackerStyle.CALENDAR -> {
                val cols = 5
                val rows = 3
                val gap = 4.dp.toPx()
                val cellW = (size.width - gap * (cols - 1)) / cols
                val cellH = (size.height - gap * (rows - 1)) / rows
                val cellSize = minOf(cellW, cellH)
                val startX = (size.width - (cellSize * cols + gap * (cols - 1))) / 2f
                val startY = (size.height - (cellSize * rows + gap * (rows - 1))) / 2f
                for (row in 0 until rows) {
                    for (col in 0 until cols) {
                        val idx = row * cols + col
                        val x = startX + col * (cellSize + gap)
                        val y = startY + row * (cellSize + gap)
                        val isOutline = idx == 3 || idx == 7
                        val filled = idx < 10 && !isOutline
                        if (isOutline) {
                            drawRoundRect(
                                color = mutedColor,
                                topLeft = Offset(x, y),
                                size = Size(cellSize, cellSize),
                                cornerRadius = CornerRadius(3.dp.toPx()),
                                style = Stroke(width = 1.5.dp.toPx())
                            )
                        } else {
                            drawRoundRect(
                                color = if (filled) accentColor else mutedColor,
                                topLeft = Offset(x, y),
                                size = Size(cellSize, cellSize),
                                cornerRadius = CornerRadius(3.dp.toPx())
                            )
                        }
                    }
                }
            }
            DayTrackerStyle.PATH -> {
                val y1 = size.height * 0.22f
                val y2 = size.height * 0.52f
                val y3 = size.height * 0.82f
                val lx = size.width * 0.16f
                val mx = size.width * 0.5f
                val rx = size.width * 0.84f
                val path = Path().apply {
                    moveTo(lx, y1)
                    lineTo(rx, y1)
                    lineTo(rx, y2)
                    lineTo(lx, y2)
                    lineTo(lx, y3)
                    lineTo(mx, y3)
                }
                drawPath(
                    path = path,
                    color = mutedColor,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )
                val nodes = listOf(
                    Offset(lx, y1) to true,
                    Offset(mx, y1) to true,
                    Offset(rx, y1) to true,
                    Offset(mx, y2) to true,
                    Offset(rx, y2) to false,
                    Offset(lx, y2) to false,
                    Offset(lx, y3) to false,
                    Offset(mx, y3) to false
                )
                nodes.forEachIndexed { idx, (center, done) ->
                    if (idx == 4) {
                        drawCircle(color = Color.White, radius = 5.5.dp.toPx(), center = center)
                        drawCircle(color = accentColor, radius = 5.5.dp.toPx(), center = center, style = Stroke(width = 1.5.dp.toPx()))
                    } else {
                        drawCircle(color = if (done) accentColor else mutedColor, radius = 5.5.dp.toPx(), center = center)
                    }
                }
            }
            DayTrackerStyle.BARS -> {
                val heights = listOf(0.55f, 0.78f, 0.35f, 0.92f, 0.68f, 0.85f, 0.32f, 0.28f)
                val gap = 4.dp.toPx()
                val barW = (size.width - gap * (heights.size - 1)) / heights.size
                heights.forEachIndexed { idx, frac ->
                    val h = size.height * frac
                    val x = idx * (barW + gap)
                    val y = size.height - h
                    val outlineOnly = idx == 2
                    if (outlineOnly) {
                        drawRoundRect(
                            color = mutedColor,
                            topLeft = Offset(x, y),
                            size = Size(barW, h),
                            cornerRadius = CornerRadius(barW / 2f),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    } else {
                        drawRoundRect(
                            color = if (idx < 6) accentColor else mutedColor,
                            topLeft = Offset(x, y),
                            size = Size(barW, h),
                            cornerRadius = CornerRadius(barW / 2f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Friendly vector mood face for Setup & Check-In 1-5 rating slider (matching Screenshot 5).
 */
@Composable
fun MoodRatingFace(
    rating: Int,
    modifier: Modifier = Modifier
) {
    val color = when (rating.coerceIn(1, 5)) {
        1 -> Color(0xFFE07A5F)
        2 -> Color(0xFFECA74E)
        3 -> Color(0xFFE7C65E)
        4 -> Color(0xFF6BBF7E)
        else -> Color(0xFF2E9E5B)
    }

    Canvas(modifier = modifier.size(72.dp)) {
        val r = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(color = color.copy(alpha = 0.28f), radius = r, center = center)

        val eyeColor = Color(0xFF5A564E)
        val eyeOffsetX = r * 0.34f
        val eyeY = center.y - r * 0.14f
        drawCircle(color = eyeColor, radius = r * 0.085f, center = Offset(center.x - eyeOffsetX, eyeY))
        drawCircle(color = eyeColor, radius = r * 0.085f, center = Offset(center.x + eyeOffsetX, eyeY))

        val mouthPath = Path()
        val mouthW = r * 0.44f
        val mouthY = center.y + r * 0.22f
        val curve = ((rating.coerceIn(1, 5) - 3) / 2f) * (r * 0.24f)
        mouthPath.moveTo(center.x - mouthW, mouthY)
        mouthPath.quadraticTo(center.x, mouthY + curve, center.x + mouthW, mouthY)
        drawPath(
            path = mouthPath,
            color = eyeColor,
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
