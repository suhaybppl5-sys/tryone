package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.unit.sp
import com.example.domain.ExperimentCatalog
import com.example.domain.ExperimentGroup
import com.example.domain.ExperimentTemplate
import com.example.ui.components.heroGradientBrush
import com.example.ui.components.iconForKey
import com.example.ui.i18n.TryOneStrings
import com.example.ui.theme.TryOneThemeDefaults
import com.example.ui.theme.TryOneWhite

/**
 * Explore / Experiments screen matching Screenshot 2.
 */
@Composable
fun ExploreScreen(
    strings: TryOneStrings,
    onGroupClick: (ExperimentGroup) -> Unit,
    onExperimentClick: (ExperimentTemplate) -> Unit,
    onCreateCustomClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = TryOneThemeDefaults.colors
    var query by rememberSaveable { mutableStateOf("") }
    val searchResults = remember(query, strings.language) {
        ExperimentCatalog.search(query, strings.language)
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.experimentsTitle,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 28.sp,
                            lineHeight = 33.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = strings.experimentsCountSubtitle(
                            ExperimentCatalog.experiments.size,
                            ExperimentCatalog.groups.size
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Surface(
                    onClick = onCreateCustomClick,
                    shape = RoundedCornerShape(16.dp),
                    color = ext.accent,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("explore_add_habit_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = strings.addHabit,
                            tint = ext.onAccent,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Search bar (filled #F1ECEE, no border, 16dp corners, ~48dp high)
            TextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(
                        text = strings.searchHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = ext.mutedText,
                        modifier = Modifier.size(22.dp)
                    )
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onBackground),
                shape = RoundedCornerShape(16.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = if (ext.isDark) ext.cardBackground else Color(0xFFF1ECEE),
                    unfocusedContainerColor = if (ext.isDark) ext.cardBackground else Color(0xFFF1ECEE),
                    disabledContainerColor = if (ext.isDark) ext.cardBackground else Color(0xFFF1ECEE),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .testTag("explore_search_input")
            )

            Spacer(modifier = Modifier.height(22.dp))

            if (query.isNotBlank()) {
                if (searchResults.isEmpty()) {
                    Text(
                        text = strings.noSearchResults,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.mutedText,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        searchResults.forEach { exp ->
                            val group = ExperimentCatalog.groupById(exp.groupId)
                            ExperimentListCard(
                                exp = exp,
                                groupColor = group.color,
                                groupSoftBg = if (ext.isDark) group.color.copy(alpha = 0.22f) else group.softBg,
                                strings = strings,
                                onClick = { onExperimentClick(exp) }
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = strings.pickedForYou,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        lineHeight = 23.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ExperimentCatalog.pickedForYou.forEach { exp ->
                        val group = ExperimentCatalog.groupById(exp.groupId)
                        Surface(
                            onClick = { onExperimentClick(exp) },
                            shape = RoundedCornerShape(20.dp),
                            color = Color.Transparent,
                            shadowElevation = 0.dp,
                            tonalElevation = 0.dp,
                            modifier = Modifier
                                .width(188.dp)
                                .height(202.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(heroGradientBrush(group.color))
                                .testTag("picked_card_${exp.id}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = iconForKey(exp.iconKey),
                                        contentDescription = null,
                                        tint = TryOneWhite,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color.White.copy(alpha = 0.22f)
                                    ) {
                                        Text(
                                            text = strings.daysOption(exp.suggestedDays),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = TryOneWhite,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            maxLines = 1
                                        )
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = exp.title(strings.language),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontSize = 17.sp,
                                            lineHeight = 21.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = TryOneWhite,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = group.title(strings.language),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TryOneWhite.copy(alpha = 0.85f),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                Text(
                    text = strings.pickAGroup,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        lineHeight = 23.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(14.dp))

                val rows = ExperimentCatalog.groups.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { group ->
                                val count = ExperimentCatalog.experimentsForGroup(group.id).size
                                val cardBg = if (ext.isDark) {
                                    group.color.copy(alpha = 0.20f)
                                } else {
                                    when (group.id) {
                                        "phone" -> Color(0xFFE8E7F8)
                                        "sleep" -> Color(0xFFE3ECF9)
                                        "body" -> Color(0xFFFBE9E1)
                                        "food" -> Color(0xFFE6F4E4)
                                        else -> group.softBg
                                    }
                                }
                                Surface(
                                    onClick = { onGroupClick(group) },
                                    shape = RoundedCornerShape(18.dp),
                                    color = cardBg,
                                    shadowElevation = 0.dp,
                                    tonalElevation = 0.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(124.dp)
                                        .testTag("group_card_${group.id}")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Icon(
                                            imageVector = iconForKey(group.iconKey),
                                            contentDescription = group.title(strings.language),
                                            tint = group.color,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Column {
                                            Text(
                                                text = group.title(strings.language),
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = MaterialTheme.colorScheme.onBackground,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = strings.groupCountLabel(count),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ext.mutedText,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Option to create a custom habit manually
                Surface(
                    onClick = onCreateCustomClick,
                    shape = RoundedCornerShape(20.dp),
                    color = ext.cardBackground,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("explore_create_custom_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ext.accentTint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null,
                                tint = ext.accent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = strings.createYourOwn,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = null,
                            tint = ext.mutedText
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExperimentListCard(
    exp: ExperimentTemplate,
    groupColor: Color,
    groupSoftBg: Color,
    strings: TryOneStrings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = TryOneThemeDefaults.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = ext.cardBackground,
        shadowElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("experiment_row_${exp.id}")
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
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(groupSoftBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconForKey(exp.iconKey),
                    contentDescription = null,
                    tint = groupColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exp.title(strings.language),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = exp.description(strings.language),
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = exp.suggestedDays.toString(),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = groupColor
                )
                Text(
                    text = strings.daysUnit,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.mutedText
                )
            }
        }
    }
}
