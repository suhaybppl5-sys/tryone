package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.TryOneBlack
import com.example.ui.theme.TryOnePink
import com.example.ui.theme.TryOneWhite

/**
 * Official TryOne Wordmark with Toggle-ON mark.
 * Brand rules:
 * - Always keeps official Poppins Bold wordmark and Pink (#D6156C) + White (#FFFFFF) toggle ON pill.
 * - Never stretched, rotated, recolored by accent setting, or turned OFF.
 * - Adapts text strictly between Black (#111111) on light and White (#FFFFFF) on dark surfaces.
 */
@Composable
fun TryOneLogo(
    isDarkBackground: Boolean,
    modifier: Modifier = Modifier,
    height: Dp = 30.dp
) {
    val textColor: Color = if (isDarkBackground) TryOneWhite else TryOneBlack
    val fontSize = (height.value * 0.96f).sp
    val toggleHeight = height * 0.72f
    val toggleWidth = toggleHeight * 1.54f

    Row(
        modifier = modifier
            .semantics { contentDescription = "TryOne" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Try",
            style = TextStyle(
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize,
                lineHeight = fontSize,
                letterSpacing = (-0.8).sp,
                color = textColor
            )
        )
        Canvas(
            modifier = Modifier
                .padding(horizontal = 2.dp)
                .size(width = toggleWidth, height = toggleHeight)
        ) {
            val w = size.width
            val h = size.height
            val corner = h / 2f
            drawRoundRect(
                color = TryOnePink,
                topLeft = Offset.Zero,
                size = Size(w, h),
                cornerRadius = CornerRadius(corner, corner)
            )
            val knobPadding = h * 0.14f
            val knobRadius = (h - knobPadding * 2f) / 2f
            val knobCenterX = w - knobPadding - knobRadius
            val knobCenterY = h / 2f
            drawCircle(
                color = TryOneWhite,
                radius = knobRadius,
                center = Offset(knobCenterX, knobCenterY)
            )
        }
        Text(
            text = "ne",
            style = TextStyle(
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize,
                lineHeight = fontSize,
                letterSpacing = (-0.8).sp,
                color = textColor
            )
        )
    }
}
