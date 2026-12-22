package com.sonnetlogic.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sonnetlogic.app.model.AppIconStyle

@Composable
fun AppIconMark(
    iconStyle: AppIconStyle,
    size: Dp,
    cornerRadius: Dp = 7.dp,
    borderColor: Color = Color(0x28FFFFFF)
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .border(1.dp, borderColor, shape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            drawRect(color = iconStyle.bg)

            if (iconStyle == AppIconStyle.OBSIDIAN) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x3310B981), Color.Transparent),
                        center = Offset(w * 0.35f, h * 0.4f),
                        radius = w * 0.7f
                    )
                )
            }

            val k = w / 64f
            // Left ring
            drawCircle(
                color = iconStyle.ring,
                radius = 11.5f * k,
                center = Offset(25f * k, 32f * k),
                style = Stroke(width = 6.5f * k)
            )
            // Right sphere with accent border
            drawCircle(
                color = iconStyle.accent,
                radius = 12f * k,
                center = Offset(41f * k, 32f * k),
                style = Stroke(width = 4f * k)
            )
            drawCircle(
                color = iconStyle.dot,
                radius = 8.5f * k,
                center = Offset(41f * k, 32f * k)
            )
        }
    }
}
