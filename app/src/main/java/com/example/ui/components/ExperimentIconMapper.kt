package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.MobileOff
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector

fun iconForKey(key: String): ImageVector = when (key) {
    "phone" -> Icons.Outlined.Smartphone
    "no_phone" -> Icons.Outlined.MobileOff
    "sleep" -> Icons.Outlined.Bedtime
    "body" -> Icons.Outlined.FitnessCenter
    "walk" -> Icons.AutoMirrored.Outlined.DirectionsWalk
    "food" -> Icons.Outlined.Restaurant
    "water" -> Icons.Outlined.WaterDrop
    "coffee" -> Icons.Outlined.LocalCafe
    "faith" -> Icons.Outlined.SelfImprovement
    "focus" -> Icons.Outlined.CenterFocusStrong
    "learning" -> Icons.Outlined.Lightbulb
    "book" -> Icons.AutoMirrored.Outlined.MenuBook
    "money" -> Icons.Outlined.Payments
    "mind" -> Icons.Outlined.Spa
    "home" -> Icons.Outlined.Home
    "alarm" -> Icons.Outlined.Alarm
    "sun" -> Icons.Outlined.WbSunny
    "heart" -> Icons.Outlined.FavoriteBorder
    else -> Icons.Outlined.AutoAwesome
}
