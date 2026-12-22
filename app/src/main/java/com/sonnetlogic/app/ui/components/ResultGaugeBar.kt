package com.sonnetlogic.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sonnetlogic.app.logic.Prediction
import com.sonnetlogic.app.logic.PredictionEngine
import com.sonnetlogic.app.ui.theme.AppPalette
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

fun progressRatioInt(total: Int): Int =
    min(100, ((total.toFloat() / PredictionEngine.MIN_SESSIONS.toFloat()) * 100f).roundToInt())

@Composable
fun ResultGaugeBar(
    palette: AppPalette,
    prediction: Prediction?,
    isThinking: Boolean,
    thinkingStep: Int,
    isReady: Boolean,
    lowRatio: Float,
    progress: Float,
    barHeight: Dp
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(barHeight)
            .clip(CircleShape)
            .background(palette.gridBg)
            .border(1.dp, palette.border, CircleShape)
    ) {
        if (isThinking) {
            val barPos = (thinkingStep % 3) * 0.35f
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.35f)
                    .align(Alignment.CenterStart)
                    .offset(x = (barPos * 120).dp)
                    .background(palette.accent)
            )
        } else if (prediction != null) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(max(0.01f, lowRatio))
                        .background(palette.low)
                )
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(max(0.01f, 1f - lowRatio))
                        .background(palette.high)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress)
                    .background(if (isReady) palette.accent else palette.textSubtle)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(2.dp)
                .align(Alignment.Center)
                .background(Color(0x99000000))
        )
    }
}
