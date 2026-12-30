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
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.domain.AppPreferences
import com.example.domain.AutoLockTimeout
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.TryOneStrings
import com.example.ui.theme.TryOneBlack
import com.example.ui.theme.TryOneThemeDefaults

/**
 * Settings screen including Profile, Appearance shortcut, Language, and Security (Screenshot 10).
 */
@Composable
fun SettingsScreen(
    preferences: AppPreferences,
    strings: TryOneStrings,
    onBack: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenPinSetup: () -> Unit,
    onSelectAutoLock: (AutoLockTimeout) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSaveUserName: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val ext = TryOneThemeDefaults.colors
    val accentReadable = if (ext.accent == ext.amberBadge && !ext.isDark) TryOneBlack else ext.accent

    var showNameDialog by rememberSaveable { mutableStateOf(false) }
    var showAutoLockDialog by rememberSaveable { mutableStateOf(false) }

    val autoLockLabel = when (preferences.autoLockTimeout) {
        AutoLockTimeout.OFF -> strings.autoLockOff
        AutoLockTimeout.IMMEDIATE -> strings.autoLockImmediate
        AutoLockTimeout.ONE_MIN -> strings.autoLockOneMin
        AutoLockTimeout.FIVE_MIN -> strings.autoLockFiveMin
    }

    if (showNameDialog) {
        var nameInput by remember { mutableStateOf(preferences.userName) }
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            containerColor = ext.cardBackground,
            shape = RoundedCornerShape(24.dp),
            title = { Text(strings.nameLabel, style = MaterialTheme.typography.titleLarge) },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { if (it.length <= 28) nameInput = it },
                    placeholder = { Text(strings.nameHint) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onSaveUserName(nameInput)
                    showNameDialog = false
                }) {
                    Text(strings.save, color = accentReadable, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) {
                    Text(strings.btnCancel, color = ext.mutedText)
                }
            }
        )
    }

    if (showAutoLockDialog) {
        AlertDialog(
            onDismissRequest = { showAutoLockDialog = false },
            containerColor = ext.cardBackground,
            shape = RoundedCornerShape(24.dp),
            title = { Text(strings.autoLock, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val items = listOf(
                        AutoLockTimeout.OFF to strings.autoLockOff,
                        AutoLockTimeout.IMMEDIATE to strings.autoLockImmediate,
                        AutoLockTimeout.ONE_MIN to strings.autoLockOneMin,
                        AutoLockTimeout.FIVE_MIN to strings.autoLockFiveMin
                    )
                    items.forEach { (timeout, label) ->
                        val selected = preferences.autoLockTimeout == timeout
                        Surface(
                            onClick = {
                                onSelectAutoLock(timeout)
                                showAutoLockDialog = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) ext.accent else ext.canvasBackground,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (selected) ext.onAccent else MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAutoLockDialog = false }) {
                    Text(strings.close, color = accentReadable, fontWeight = FontWeight.Bold)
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
                        .testTag("settings_back_button")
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
                    text = strings.settingsTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Profile & Appearance card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ext.cardBackground,
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    SettingsRowItem(
                        icon = Icons.Outlined.Person,
                        title = strings.nameLabel,
                        subtitle = preferences.userName.ifBlank { strings.nameHint },
                        onClick = { showNameDialog = true },
                        testTag = "settings_name_row"
                    )
                    HorizontalDivider(
                        color = ext.borderSubtle,
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                    SettingsRowItem(
                        icon = Icons.Outlined.Palette,
                        title = strings.appearanceTitle,
                        subtitle = strings.appearanceSubtitle,
                        onClick = onOpenAppearance,
                        testTag = "settings_appearance_row"
                    )
                }
            }

            // Security Section (Screenshot 10)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.sectionSecurity,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ext.cardBackground,
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        SettingsRowItem(
                            icon = Icons.Outlined.Lock,
                            title = if (preferences.hasPinEnabled) strings.changePin else strings.setPin,
                            subtitle = if (preferences.hasPinEnabled) strings.pinEnabledSubtitle else strings.pinOffSubtitle,
                            onClick = onOpenPinSetup,
                            testTag = "settings_change_pin_row"
                        )
                        HorizontalDivider(
                            color = ext.borderSubtle,
                            modifier = Modifier.padding(horizontal = 18.dp)
                        )
                        SettingsRowItem(
                            icon = Icons.Outlined.Timer,
                            title = strings.autoLock,
                            subtitle = autoLockLabel,
                            onClick = {
                                if (preferences.hasPinEnabled) showAutoLockDialog = true
                                else onOpenPinSetup()
                            },
                            testTag = "settings_autolock_row"
                        )
                    }
                }
            }

            // Language
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.sectionLanguage,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LangPill(
                        label = strings.langSomali,
                        selected = preferences.language == AppLanguage.SOMALI,
                        onClick = { onSelectLanguage(AppLanguage.SOMALI) },
                        modifier = Modifier.weight(1f),
                        testTag = "language_somali_button"
                    )
                    LangPill(
                        label = strings.langEnglish,
                        selected = preferences.language == AppLanguage.ENGLISH,
                        onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
                        modifier = Modifier.weight(1f),
                        testTag = "language_english_button"
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = strings.versionLabel(BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
                style = MaterialTheme.typography.labelSmall,
                color = ext.mutedText,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp)
            )
        }
    }
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    val ext = TryOneThemeDefaults.colors
    val accentReadable = if (ext.accent == ext.amberBadge && !ext.isDark) TryOneBlack else ext.accent

    Surface(
        onClick = onClick,
        color = androidx.compose.ui.graphics.Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ext.accentTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentReadable,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
            }
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = ext.mutedText
            )
        }
    }
}

@Composable
private fun LangPill(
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
