package com.sonnetlogic.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonnetlogic.app.model.ThinkingAnimStyle
import com.sonnetlogic.app.ui.theme.AppPalette
import kotlin.math.min

val THINKING_STEPS = listOf(
    "1. Tính xu hướng 10 ván gần nhất...",
    "2. Quét cầu bệt / cầu đảo 4 ván cuối...",
    "3. Kiểm tra hồi quy về trung bình..."
)

@Composable
fun ThinkingVisualView(
    palette: AppPalette,
    style: ThinkingAnimStyle,
    stepText: String,
    stepIndex: Int,
    animate: Boolean,
    compact: Boolean = false
) {
    val infinite = rememberInfiniteTransition(label = "thinking")
    val phaseLinear by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "linear"
    )
    val phaseWave by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave"
    )
    val tLin = if (animate) phaseLinear else 0.45f
    val tWave = if (animate) phaseWave else 0.6f

    when (style) {
        ThinkingAnimStyle.PULSE -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                Canvas(modifier = Modifier.size(if (compact) 32.dp else 40.dp)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxR = size.minDimension / 2f
                    val colors = listOf(palette.low, palette.high, palette.accent)
                    colors.forEachIndexed { idx, col ->
                        val p = ((tLin + idx * 0.33f) % 1f)
                        drawCircle(
                            color = col.copy(alpha = (1f - p) * 0.85f),
                            radius = maxR * (0.28f + 0.72f * p),
                            center = center,
                            style = Stroke(width = 2.5.dp.toPx())
                        )
                    }
                    drawCircle(color = palette.accent, radius = maxR * 0.22f, center = center)
                }
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = stepText,
                        color = palette.text,
                        fontSize = if (compact) 11.sp else 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = palette.fontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!compact) {
                        Text(
                            text = "Đang đồng bộ chuỗi phiên & bệt hiện tại",
                            color = palette.textMuted,
                            fontSize = 10.sp,
                            fontFamily = palette.fontFamily,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        ThinkingAnimStyle.MATRIX -> {
            val baseHeights = listOf(0.45f, 0.82f, 0.58f, 1f, 0.72f, 0.9f, 0.54f, 0.85f, 0.42f)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                Row(
                    modifier = Modifier.height(if (compact) 24.dp else 34.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    baseHeights.forEachIndexed { i, base ->
                        val localPhase = ((tLin + i * 0.11f) % 1f)
                        val pulse = if (localPhase < 0.5f) localPhase * 2f else (1f - localPhase) * 2f
                        val frac = (0.28f + base * 0.72f * (0.4f + 0.6f * pulse)).coerceIn(0.25f, 1f)
                        val col = when (i % 3) {
                            0 -> palette.low
                            1 -> palette.accent
                            else -> palette.high
                        }
                        Box(
                            modifier = Modifier
                                .width(5.dp)
                                .fillMaxHeight(frac)
                                .clip(CircleShape)
                                .background(col)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = stepText,
                        color = palette.text,
                        fontSize = if (compact) 11.sp else 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = palette.fontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!compact) {
                        Text(
                            text = "Quét mẫu L/H theo tần suất",
                            color = palette.textMuted,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        ThinkingAnimStyle.ORBIT -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                val shiftDp = ((tWave * 2f - 1f) * 18f).dp
                Box(
                    modifier = Modifier
                        .width(62.dp)
                        .height(34.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(56.dp)
                            .height(20.dp)
                            .clip(CircleShape)
                            .border(1.dp, palette.border, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .offset(x = shiftDp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(palette.low),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "L",
                            color = palette.lowText,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .offset(x = -shiftDp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(palette.high),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "H",
                            color = palette.highText,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = stepText,
                        color = palette.text,
                        fontSize = if (compact) 11.sp else 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = palette.fontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!compact) {
                        Text(
                            text = "Cân bằng hai nhánh L · H",
                            color = palette.textMuted,
                            fontSize = 10.sp,
                            fontFamily = palette.fontFamily,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        ThinkingAnimStyle.TYPEWRITER -> {
            val filled = (((stepIndex % 3) + 1) * 3).coerceAtMost(10)
            val bar = "█".repeat(filled) + "░".repeat(10 - filled)
            val cursorVisible = !animate || tLin < 0.55f
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.gridBg)
                    .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = if (compact) 6.dp else 9.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = ">",
                        color = palette.accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = stepText,
                        color = palette.text,
                        fontSize = if (compact) 11.sp else 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Box(
                        modifier = Modifier
                            .width(7.dp)
                            .height(13.dp)
                            .background(if (cursorVisible) palette.accent else Color.Transparent)
                    )
                }
                if (!compact) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "[$bar]",
                            color = palette.lowTop,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "${min(99, (stepIndex + 1) * 31)}%",
                            color = palette.textMuted,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        ThinkingAnimStyle.SHIMMER -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.gridBg)
                    .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = if (compact) 6.dp else 9.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "L --%",
                        color = palette.lowTop.copy(alpha = 0.65f),
                        fontSize = if (compact) 13.sp else 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = stepText,
                        color = palette.text,
                        fontSize = if (compact) 11.sp else 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = palette.fontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "--% H",
                        color = palette.highTop.copy(alpha = 0.65f),
                        fontSize = if (compact) 13.sp else 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace
                    )
                }
                if (!compact) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(palette.surface)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(0.45f)
                                .offset(x = ((tWave * 130f).dp))
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(palette.low, palette.accent, palette.high)
                                    )
                                )
                        )
                    }
                }
            }
        }

        ThinkingAnimStyle.SCANNER -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    repeat(3) { i ->
                        val p = ((tLin + i * 0.22f) % 1f)
                        val dotAlpha = if (animate) (0.3f + 0.7f * (1f - kotlin.math.abs(p - 0.5f) * 2f)) else 0.85f
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .alpha(dotAlpha)
                                .clip(CircleShape)
                                .background(palette.accent)
                        )
                    }
                    Text(
                        text = stepText,
                        color = palette.text,
                        fontSize = if (compact) 11.sp else 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = palette.fontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .height(if (compact) 7.dp else 11.dp)
                        .clip(CircleShape)
                        .background(palette.gridBg)
                        .border(1.dp, palette.border, CircleShape)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(0.42f)
                            .offset(x = (tWave * 140f).dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        palette.accent,
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }
            }
        }
    }
}
