package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.ui.components.TryOneLogo
import com.example.ui.components.TryOnePrimaryButton
import com.example.ui.components.iconForKey
import com.example.ui.i18n.TryOneStrings
import com.example.ui.theme.GroupBody
import com.example.ui.theme.GroupFaith
import com.example.ui.theme.GroupFood
import com.example.ui.theme.GroupHome
import com.example.ui.theme.GroupLearning
import com.example.ui.theme.GroupMoney
import com.example.ui.theme.GroupPhone
import com.example.ui.theme.GroupSleep
import com.example.ui.theme.TryOneAmber
import com.example.ui.theme.TryOnePink
import com.example.ui.theme.TryOneThemeDefaults
import com.example.ui.theme.TryOneWhite

private val CustomHabitIcons = listOf(
    "spark", "book", "walk", "sleep", "water",
    "focus", "faith", "heart", "money", "home", "phone", "body"
)

private val CustomHabitColors = listOf(
    TryOnePink to 0xFFD6156CL,
    GroupSleep to 0xFF2F5BB8L,
    GroupFaith to 0xFF0F7A74L,
    GroupPhone to 0xFF6B4EE6L,
    GroupBody to 0xFFD9643AL,
    GroupFood to 0xFF3D9A4CL,
    GroupLearning to 0xFF1D80B8L,
    GroupMoney to 0xFF1B8A5AL,
    TryOneAmber to 0xFFFFB020L,
    GroupHome to 0xFFBE3B6EL
)

@Composable
fun CreateHabitScreen(
    strings: TryOneStrings,
    onBack: () -> Unit,
    onStartHabit: (title: String, durationDays: Int, iconKey: String, accentHex: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val ext = TryOneThemeDefaults.colors
    var title by rememberSaveable { mutableStateOf("") }
    var selectedDuration by rememberSaveable { mutableIntStateOf(14) }
    var selectedIcon by rememberSaveable { mutableStateOf("spark") }
    var selectedColorHex by rememberSaveable { mutableLongStateOf(0xFFD6156CL) }
    var showError by rememberSaveable { mutableStateOf(false) }
    var showCustomDialog by rememberSaveable { mutableStateOf(false) }

    val selectedColor = Color(selectedColorHex)

    if (showCustomDialog) {
        CustomDaysDialog(
            initialDays = selectedDuration,
            strings = strings,
            accentColor = selectedColor,
            onDismiss = { showCustomDialog = false },
            onConfirm = {
                selectedDuration = it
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
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = ext.cardBackground,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("create_back_button")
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
                TryOneLogo(isDarkBackground = ext.isDark, height = 24.dp)
                Spacer(modifier = Modifier.size(48.dp))
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = strings.addHabit,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = strings.oneHabitPrinciple,
                style = MaterialTheme.typography.bodySmall,
                color = ext.mutedText
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Title + live preview badge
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(selectedColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = iconForKey(selectedIcon),
                                contentDescription = null,
                                tint = if (selectedColorHex == 0xFFFFB020L) Color(0xFF111111) else TryOneWhite,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Text(
                            text = title.ifBlank { strings.habitInputLabel },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (title.isBlank()) ext.mutedText else MaterialTheme.colorScheme.onBackground,
                            maxLines = 1
                        )
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            if (showError && it.isNotBlank()) showError = false
                        },
                        placeholder = { Text(strings.habitInputHint, color = ext.mutedText) },
                        singleLine = true,
                        isError = showError,
                        supportingText = if (showError) {
                            { Text(strings.habitTitleError, style = MaterialTheme.typography.labelSmall) }
                        } else null,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (title.isBlank()) showError = true
                                else onStartHabit(title, selectedDuration, selectedIcon, selectedColorHex)
                            }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = if (ext.isDark) ext.canvasBackground else Color(0xFFEFEEF0),
                            unfocusedContainerColor = if (ext.isDark) ext.canvasBackground else Color(0xFFEFEEF0)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("habit_title_input")
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Icon picker
            Text(
                text = strings.chooseIcon,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CustomHabitIcons.forEach { key ->
                    val isSelected = selectedIcon == key
                    Surface(
                        onClick = { selectedIcon = key },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) selectedColor else ext.cardBackground,
                        border = if (isSelected) null else BorderStroke(1.dp, ext.borderSubtle),
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("custom_icon_$key")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = iconForKey(key),
                                contentDescription = key,
                                tint = when {
                                    isSelected && selectedColorHex == 0xFFFFB020L -> Color(0xFF111111)
                                    isSelected -> TryOneWhite
                                    else -> MaterialTheme.colorScheme.onBackground
                                },
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Color picker
            Text(
                text = strings.chooseColor,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CustomHabitColors.forEach { (color, hex) ->
                    val isSelected = selectedColorHex == hex
                    Surface(
                        onClick = { selectedColorHex = hex },
                        shape = CircleShape,
                        color = color,
                        modifier = Modifier
                            .size(48.dp)
                            .then(
                                if (isSelected) {
                                    Modifier.border(3.dp, MaterialTheme.colorScheme.onBackground, CircleShape)
                                } else Modifier
                            )
                            .testTag("custom_color_${hex.toString(16)}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = null,
                                    tint = if (hex == 0xFFFFB020L) Color(0xFF111111) else TryOneWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = strings.howManyDays,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(12.dp))

            DurationPickerGrid(
                presets = listOf(3, 7, 10, 14, 21, 30),
                suggestedDays = 7,
                selectedDays = selectedDuration,
                accentColor = selectedColor,
                strings = strings,
                onSelectDays = { selectedDuration = it },
                onOpenCustom = { showCustomDialog = true }
            )

            Spacer(modifier = Modifier.height(28.dp))

            TryOnePrimaryButton(
                text = strings.btnStart,
                enabled = title.isNotBlank(),
                onClick = {
                    if (title.isBlank()) showError = true
                    else onStartHabit(title, selectedDuration, selectedIcon, selectedColorHex)
                },
                testTag = "start_habit_submit_button"
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
