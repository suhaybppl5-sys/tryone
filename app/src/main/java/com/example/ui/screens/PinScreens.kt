package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.TryOneLogo
import com.example.ui.i18n.TryOneStrings
import com.example.ui.theme.TryOnePink
import com.example.ui.theme.TryOneThemeDefaults

/**
 * Full-screen PIN Lock Gate shown when PIN lock is enabled and app resumes after auto-lock timeout.
 */
@Composable
fun PinLockScreen(
    strings: TryOneStrings,
    onAttemptUnlock: (String) -> Boolean
) {
    val ext = TryOneThemeDefaults.colors
    var entered by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ext.canvasBackground)
            .padding(horizontal = 28.dp, vertical = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            TryOneLogo(isDarkBackground = ext.isDark, height = 30.dp)
            Text(
                text = strings.unlockWithPin,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            PinDots(length = entered.length)
            if (error != null) {
                Text(
                    text = error.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = TryOnePink
                )
            } else {
                Spacer(modifier = Modifier.height(18.dp))
            }
            PinKeypad(
                onDigit = { digit ->
                    if (entered.length < 4) {
                        error = null
                        entered += digit
                        if (entered.length == 4) {
                            val ok = onAttemptUnlock(entered)
                            if (!ok) {
                                error = strings.wrongPin
                                entered = ""
                            }
                        }
                    }
                },
                onBackspace = {
                    if (entered.isNotEmpty()) {
                        entered = entered.dropLast(1)
                        error = null
                    }
                }
            )
        }
    }
}

/**
 * Setup / Change / Remove 4-digit PIN screen.
 */
@Composable
fun PinSetupScreen(
    hasExistingPin: Boolean,
    strings: TryOneStrings,
    onBack: () -> Unit,
    onPinConfirmed: (String) -> Unit,
    onRemovePin: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = TryOneThemeDefaults.colors
    var step by remember { mutableStateOf(0) } // 0 = create, 1 = confirm
    var firstPin by remember { mutableStateOf("") }
    var current by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ext.canvasBackground)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = ext.cardBackground,
            shadowElevation = 0.dp,
            modifier = Modifier
                .size(48.dp)
                .align(Alignment.TopStart)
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

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = if (step == 0) strings.createPinTitle else strings.confirmPinTitle,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            PinDots(length = current.length)
            if (error != null) {
                Text(text = error.orEmpty(), style = MaterialTheme.typography.bodySmall, color = TryOnePink)
            } else {
                Spacer(modifier = Modifier.height(18.dp))
            }
            PinKeypad(
                onDigit = { digit ->
                    if (current.length < 4) {
                        error = null
                        current += digit
                        if (current.length == 4) {
                            if (step == 0) {
                                firstPin = current
                                current = ""
                                step = 1
                            } else if (current == firstPin) {
                                onPinConfirmed(current)
                            } else {
                                error = strings.pinMismatch
                                current = ""
                                firstPin = ""
                                step = 0
                            }
                        }
                    }
                },
                onBackspace = {
                    if (current.isNotEmpty()) current = current.dropLast(1)
                }
            )
            if (hasExistingPin) {
                TextButton(
                    onClick = onRemovePin,
                    modifier = Modifier.testTag("remove_pin_button")
                ) {
                    Text(
                        text = strings.removePin,
                        color = TryOnePink,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun PinDots(length: Int) {
    val ext = TryOneThemeDefaults.colors
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        repeat(4) { i ->
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(if (i < length) ext.accent else ext.cardBackground)
                    .border(2.dp, if (i < length) ext.accent else ext.borderSubtle, CircleShape)
            )
        }
    }
}

@Composable
private fun PinKeypad(
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit
) {
    val ext = TryOneThemeDefaults.colors
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9")
    )
    Column(verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                row.forEach { digit ->
                    Surface(
                        onClick = { onDigit(digit) },
                        shape = CircleShape,
                        color = ext.cardBackground,
                        modifier = Modifier
                            .size(72.dp)
                            .testTag("pin_key_$digit")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = digit,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            Spacer(modifier = Modifier.size(72.dp))
            Surface(
                onClick = { onDigit("0") },
                shape = CircleShape,
                color = ext.cardBackground,
                modifier = Modifier
                    .size(72.dp)
                    .testTag("pin_key_0")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "0",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
            Surface(
                onClick = onBackspace,
                shape = CircleShape,
                color = ext.cardBackground,
                modifier = Modifier
                    .size(72.dp)
                    .testTag("pin_key_back")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Backspace,
                        contentDescription = "Backspace",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}
