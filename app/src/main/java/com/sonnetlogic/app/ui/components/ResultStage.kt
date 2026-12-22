package com.sonnetlogic.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonnetlogic.app.logic.HistoryStats
import com.sonnetlogic.app.logic.Prediction
import com.sonnetlogic.app.logic.PredictionEngine
import com.sonnetlogic.app.logic.Side
import com.sonnetlogic.app.logic.Token
import com.sonnetlogic.app.model.AnimationStyle
import com.sonnetlogic.app.model.ResultHeight
import com.sonnetlogic.app.model.ResultStyle
import com.sonnetlogic.app.model.ThinkingAnimStyle
import com.sonnetlogic.app.ui.theme.AppPalette
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private fun resultStageHeight(style: ResultStyle, height: ResultHeight, isTablet: Boolean): Dp {
    return when (height) {
        ResultHeight.COMPACT -> when (style) {
            ResultStyle.COMPACT -> if (isTablet) 66.dp else 62.dp
            ResultStyle.SPLIT -> if (isTablet) 104.dp else 96.dp
            ResultStyle.HERO, ResultStyle.CARDS -> if (isTablet) 110.dp else 102.dp
            ResultStyle.EDITORIAL -> if (isTablet) 118.dp else 108.dp
            ResultStyle.RING -> if (isTablet) 122.dp else 114.dp
            ResultStyle.DASHBOARD -> if (isTablet) 128.dp else 118.dp
            ResultStyle.SPOTLIGHT -> if (isTablet) 132.dp else 122.dp
        }
        ResultHeight.NORMAL -> when (style) {
            ResultStyle.COMPACT -> if (isTablet) 78.dp else 72.dp
            ResultStyle.SPLIT -> if (isTablet) 122.dp else 112.dp
            ResultStyle.HERO, ResultStyle.CARDS -> if (isTablet) 132.dp else 120.dp
            ResultStyle.EDITORIAL -> if (isTablet) 138.dp else 128.dp
            ResultStyle.RING -> if (isTablet) 144.dp else 134.dp
            ResultStyle.DASHBOARD -> if (isTablet) 150.dp else 138.dp
            ResultStyle.SPOTLIGHT -> if (isTablet) 154.dp else 142.dp
        }
        ResultHeight.TALL -> when (style) {
            ResultStyle.COMPACT -> if (isTablet) 94.dp else 86.dp
            ResultStyle.SPLIT -> if (isTablet) 144.dp else 130.dp
            ResultStyle.HERO, ResultStyle.CARDS -> if (isTablet) 156.dp else 144.dp
            ResultStyle.EDITORIAL -> if (isTablet) 164.dp else 152.dp
            ResultStyle.RING -> if (isTablet) 168.dp else 156.dp
            ResultStyle.DASHBOARD -> if (isTablet) 174.dp else 160.dp
            ResultStyle.SPOTLIGHT -> if (isTablet) 180.dp else 166.dp
        }
    }
}

@Composable
fun ResultStageView(
    palette: AppPalette,
    prediction: Prediction?,
    errorText: String?,
    isThinking: Boolean,
    thinkingStep: Int,
    thinkingAnimStyle: ThinkingAnimStyle,
    stats: HistoryStats,
    resultStyle: ResultStyle,
    resultHeight: ResultHeight,
    resultKey: Int,
    animStyle: AnimationStyle,
    animate: Boolean,
    isTablet: Boolean
) {
    val cardShape = RoundedCornerShape(palette.cardRadius)
    val boxHeight = resultStageHeight(resultStyle, resultHeight, isTablet)
    val progressTarget = min(1f, stats.total.toFloat() / PredictionEngine.MIN_SESSIONS.toFloat())
    val animSpecFloat: FiniteAnimationSpec<Float> = when (animStyle) {
        AnimationStyle.SPRING -> spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow)
        AnimationStyle.ZOOM -> tween(240)
        AnimationStyle.SMOOTH -> tween(280)
        AnimationStyle.INSTANT -> tween(0)
    }
    val animatedProgress by animateFloatAsState(progressTarget, animSpecFloat, label = "prog")
    val progress = if (animate) animatedProgress else progressTarget

    val lowRatioTarget = if (prediction != null) prediction.firstPercent / 100f else progressTarget
    val animatedLowRatio by animateFloatAsState(lowRatioTarget, animSpecFloat, label = "ratio")
    val lowRatio = if (animate) animatedLowRatio else lowRatioTarget

    val popScale = remember { Animatable(1f) }
    LaunchedEffect(resultKey, animate, animStyle) {
        if (animate && resultKey > 0 && !isThinking) {
            val startScale = if (animStyle == AnimationStyle.ZOOM) 0.90f else 0.96f
            popScale.snapTo(startScale)
            popScale.animateTo(1f, animSpecFloat)
        } else {
            popScale.snapTo(1f)
        }
    }

    val isReady = stats.total >= PredictionEngine.MIN_SESSIONS
    val lLeads = prediction != null && !isThinking && prediction.firstPercent > prediction.secondPercent
    val hLeads = prediction != null && !isThinking && prediction.secondPercent > prediction.firstPercent
    val delta = if (prediction != null) kotlin.math.abs(prediction.firstPercent - prediction.secondPercent) else 0
    val stepText = THINKING_STEPS[thinkingStep % THINKING_STEPS.size]

    val pickText = if (prediction?.pick == Side.TAI) "TÀI (H)" else "XỈU (L)"
    val signalParts = buildList {
        if (prediction != null) {
            if (prediction.patternSignal == "streak") add("Cầu bệt +1.0")
            else if (prediction.patternSignal == "alternate") add("Cầu đảo +1.0")
            when (prediction.reversionSide) {
                "both" -> add("Hồi quy cả 2 +0.5")
                "Tai" -> add("Hồi quy Tài +0.5")
                "Xiu" -> add("Hồi quy Xỉu +0.5")
            }
            if (prediction.tieBrokenRandom) add("Cân bằng → chọn ngẫu nhiên")
        }
    }
    val signalSummary = if (signalParts.isNotEmpty()) signalParts.joinToString(" · ") else "Xu hướng 10 ván"

    val verdictLabel = when {
        isThinking -> stepText
        errorText != null -> errorText
        prediction != null -> "Chọn: $pickText · $signalSummary"
        isReady -> "Đủ ${PredictionEngine.MIN_SESSIONS} phiên · Nhấn Dự đoán"
        else -> "Cần thêm ${PredictionEngine.MIN_SESSIONS - stats.total} phiên"
    }

    val statusText = when {
        isThinking -> stepText
        errorText != null -> errorText
        prediction != null -> "Chọn $pickText · $signalSummary"
        isReady -> "Đủ ${PredictionEngine.MIN_SESSIONS} phiên · Nhấn Dự đoán"
        else -> "Cần thêm ${PredictionEngine.MIN_SESSIONS - stats.total} phiên nữa"
    }

    val streakText = if (stats.currentStreakToken != null && stats.currentStreakLength >= 2) {
        "${if (stats.currentStreakLength >= 4) "Rồng " else "Chuỗi "}${stats.currentStreakToken.name}×${stats.currentStreakLength}"
    } else "—"

    val footerStrip: @Composable () -> Unit = {
        HorizontalDivider(thickness = 1.dp, color = palette.border)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .background(palette.gridBg.copy(alpha = 0.65f))
                .padding(horizontal = if (isTablet) 22.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Tổng ${stats.total}  ·  ${stats.lowCount}L/${stats.highCount}H  ·  Bệt ${stats.maxLowStreak}/${stats.maxHighStreak}  ·  Rồng ${stats.dragonRuns}",
                color = palette.textMuted,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = streakText,
                color = when (stats.currentStreakToken) {
                    Token.L -> palette.lowTop
                    Token.H -> palette.highTop
                    null -> palette.textSubtle
                },
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                maxLines = 1
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(boxHeight)
            .clip(cardShape)
            .background(palette.surface)
            .border(1.dp, palette.border, cardShape)
    ) {
        if (isThinking) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = if (isTablet) 22.dp else 12.dp),
                contentAlignment = Alignment.Center
            ) {
                ThinkingVisualView(
                    palette = palette,
                    style = thinkingAnimStyle,
                    stepText = stepText,
                    stepIndex = thinkingStep,
                    animate = animate,
                    compact = resultStyle == ResultStyle.COMPACT
                )
            }
            if (resultStyle != ResultStyle.COMPACT) footerStrip()
        } else {
            when (resultStyle) {
                ResultStyle.COMPACT -> {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = popScale.value
                                scaleY = popScale.value
                            }
                            .padding(horizontal = if (isTablet) 22.dp else 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (prediction != null) "L ${prediction.firstText}" else "L --%",
                            color = if (prediction != null) palette.lowTop else palette.textSubtle,
                            fontSize = if (isTablet) 28.sp else 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = verdictLabel,
                                color = if (errorText != null) palette.highTop else palette.textMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = palette.fontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            ResultGaugeBar(palette, prediction, false, thinkingStep, isReady, lowRatio, progress, 10.dp)
                        }
                        Text(
                            text = if (prediction != null) "${prediction.secondText} H" else "--% H",
                            color = if (prediction != null) palette.highTop else palette.textSubtle,
                            fontSize = if (isTablet) 28.sp else 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1
                        )
                    }
                }

                ResultStyle.SPOTLIGHT -> {
                    val leadColor = when {
                        lLeads -> palette.low
                        hLeads -> palette.high
                        else -> palette.accent
                    }
                    val leadSoft = when {
                        lLeads -> palette.lowSoft
                        hLeads -> palette.highSoft
                        else -> palette.gridBg
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = popScale.value
                                scaleY = popScale.value
                            }
                            .padding(horizontal = if (isTablet) 24.dp else 14.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = prediction?.firstText ?: "--%",
                                    color = if (prediction != null) palette.lowTop else palette.textSubtle,
                                    fontSize = if (isTablet) 42.sp else 32.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Column {
                                    Text("L · THẤP", color = palette.lowTop, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, fontFamily = palette.fontFamily)
                                    Text("${stats.lowCount} lần · bệt ${stats.maxLowStreak}", color = palette.textMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                }
                            }

                            if (isTablet) {
                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(leadSoft)
                                        .border(1.dp, if (prediction != null || errorText != null) leadColor else palette.border, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = verdictLabel,
                                        color = if (errorText != null) palette.highTop else if (prediction != null) leadColor else palette.text,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = palette.fontFamily
                                    )
                                    Text(
                                        text = if (prediction != null) "Tính từ ${stats.total} phiên" else "Sẵn sàng ${progressRatioInt(stats.total)}%",
                                        color = palette.textMuted,
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("H · CAO", color = palette.highTop, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, fontFamily = palette.fontFamily)
                                    Text("${stats.highCount} lần · bệt ${stats.maxHighStreak}", color = palette.textMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                }
                                Text(
                                    text = prediction?.secondText ?: "--%",
                                    color = if (prediction != null) palette.highTop else palette.textSubtle,
                                    fontSize = if (isTablet) 42.sp else 32.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        if (!isTablet) {
                            Text(
                                text = verdictLabel,
                                color = if (errorText != null) palette.highTop else if (prediction != null) leadColor else palette.textMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = palette.fontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }

                        ResultGaugeBar(palette, prediction, false, thinkingStep, isReady, lowRatio, progress, if (isTablet) 20.dp else 16.dp)
                    }
                    footerStrip()
                }

                ResultStyle.DASHBOARD -> {
                    val lowShare = if (stats.total > 0) ((stats.lowCount * 100f) / stats.total).roundToInt() else 0
                    val highShare = if (stats.total > 0) 100 - lowShare else 0
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = popScale.value
                                scaleY = popScale.value
                            }
                            .padding(horizontal = if (isTablet) 16.dp else 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.lowSoft)
                                .border(if (lLeads) 2.dp else 1.dp, if (lLeads) palette.low else palette.border, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("L · THẤP", color = palette.lowTop, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, fontFamily = palette.fontFamily)
                                Text("${stats.lowCount}/${stats.total}", color = palette.textMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            }
                            Text(
                                text = prediction?.firstText ?: "--%",
                                color = if (prediction != null) palette.lowTop else palette.textSubtle,
                                fontSize = if (isTablet) 34.sp else 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape)
                                    .background(palette.gridBg)
                            ) {
                                val fill = (if (prediction != null) prediction.firstPercent else lowShare) / 100f
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(fill.coerceIn(0f, 1f))
                                        .clip(CircleShape)
                                        .background(palette.low)
                                )
                            }
                        }

                        if (isTablet) {
                            Column(
                                modifier = Modifier
                                    .width(176.dp)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.gridBg)
                                    .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Text("TRẠNG THÁI", color = palette.textSubtle, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = palette.fontFamily)
                                Text(
                                    text = verdictLabel,
                                    color = if (errorText != null) palette.highTop else if (lLeads) palette.lowTop else if (hLeads) palette.highTop else palette.accent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = palette.fontFamily,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                                Text(
                                    text = "Bệt ${stats.maxLowStreak}/${stats.maxHighStreak} · Rồng ${stats.dragonRuns}",
                                    color = palette.textMuted,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.highSoft)
                                .border(if (hLeads) 2.dp else 1.dp, if (hLeads) palette.high else palette.border, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.End
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${stats.highCount}/${stats.total}", color = palette.textMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                Text("H · CAO", color = palette.highTop, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, fontFamily = palette.fontFamily)
                            }
                            Text(
                                text = prediction?.secondText ?: "--%",
                                color = if (prediction != null) palette.highTop else palette.textSubtle,
                                fontSize = if (isTablet) 34.sp else 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape)
                                    .background(palette.gridBg),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                val fill = (if (prediction != null) prediction.secondPercent else highShare) / 100f
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(fill.coerceIn(0f, 1f))
                                        .clip(CircleShape)
                                        .background(palette.high)
                                )
                            }
                        }
                    }
                    footerStrip()
                }

                ResultStyle.RING -> {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = popScale.value
                                scaleY = popScale.value
                            }
                            .padding(horizontal = if (isTablet) 24.dp else 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(palette.low))
                                Text("L · Thấp", color = palette.lowTop, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = palette.fontFamily)
                            }
                            Text(
                                text = prediction?.firstText ?: "--%",
                                color = if (prediction != null) palette.lowTop else palette.textSubtle,
                                fontSize = if (isTablet) 40.sp else 30.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text("${stats.lowCount} phiên · bệt ${stats.maxLowStreak}", color = palette.textMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }

                        Box(
                            modifier = Modifier.size(if (isTablet) 90.dp else 78.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val sweepColor = if (prediction != null) palette.low else if (isReady) palette.accent else palette.textSubtle
                            val trackColor = if (prediction != null) palette.high else palette.border
                            val sweepDeg = 360f * lowRatio.coerceIn(0f, 1f)
                            Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                                val strokePx = 9.dp.toPx()
                                drawArc(
                                    color = trackColor,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = sweepColor,
                                    startAngle = -90f,
                                    sweepAngle = sweepDeg,
                                    useCenter = false,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = when {
                                        errorText != null -> "!"
                                        prediction != null -> if (delta == 0) "50/50" else "+$delta%"
                                        else -> "${stats.total}/10"
                                    },
                                    color = when {
                                        errorText != null -> palette.highTop
                                        lLeads -> palette.lowTop
                                        hLeads -> palette.highTop
                                        prediction != null -> palette.accent
                                        else -> palette.text
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = when {
                                        prediction == null -> "Tiến độ"
                                        lLeads -> "L dẫn"
                                        hLeads -> "H dẫn"
                                        else -> "Bằng"
                                    },
                                    color = palette.textSubtle,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = palette.fontFamily
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text("H · Cao", color = palette.highTop, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = palette.fontFamily)
                                Box(Modifier.size(8.dp).clip(CircleShape).background(palette.high))
                            }
                            Text(
                                text = prediction?.secondText ?: "--%",
                                color = if (prediction != null) palette.highTop else palette.textSubtle,
                                fontSize = if (isTablet) 40.sp else 30.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text("${stats.highCount} phiên · bệt ${stats.maxHighStreak}", color = palette.textMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                    footerStrip()
                }

                ResultStyle.EDITORIAL -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = popScale.value
                                scaleY = popScale.value
                            }
                            .padding(horizontal = if (isTablet) 26.dp else 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "THÔNG BÁO DỰ ĐOÁN",
                                color = palette.textSubtle,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = palette.fontFamily
                            )
                            Text(
                                text = verdictLabel,
                                color = if (errorText != null) palette.highTop else if (lLeads) palette.lowTop else if (hLeads) palette.highTop else palette.accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = palette.fontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Thấp (L)", color = palette.lowTop, fontSize = if (isTablet) 13.sp else 11.sp, fontWeight = FontWeight.Bold, fontFamily = palette.fontFamily)
                                Text(
                                    text = prediction?.firstText ?: "--%",
                                    color = if (prediction != null) palette.lowTop else palette.textSubtle,
                                    fontSize = if (isTablet) 42.sp else 32.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(38.dp)
                                    .background(palette.border)
                            )
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = prediction?.secondText ?: "--%",
                                    color = if (prediction != null) palette.highTop else palette.textSubtle,
                                    fontSize = if (isTablet) 42.sp else 32.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text("Cao (H)", color = palette.highTop, fontSize = if (isTablet) 13.sp else 11.sp, fontWeight = FontWeight.Bold, fontFamily = palette.fontFamily)
                            }
                        }
                    }
                    footerStrip()
                }

                ResultStyle.SPLIT -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = popScale.value
                                scaleY = popScale.value
                            }
                            .padding(horizontal = if (isTablet) 22.dp else 14.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("L · Thấp (${stats.lowCount})", color = palette.lowTop, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = palette.fontFamily)
                            Text(
                                text = verdictLabel,
                                color = if (errorText != null) palette.highTop else palette.textMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = palette.fontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text("(${stats.highCount}) H · Cao", color = palette.highTop, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = palette.fontFamily)
                        }
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.gridBg)
                                .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                        ) {
                            if (prediction != null) {
                                Row(modifier = Modifier.fillMaxSize()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .weight(max(0.05f, lowRatio))
                                            .background(palette.low)
                                            .padding(horizontal = 14.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        Text(
                                            text = prediction.firstText,
                                            color = palette.lowText,
                                            fontSize = if (isTablet) 24.sp else 20.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .weight(max(0.05f, 1f - lowRatio))
                                            .background(palette.high)
                                            .padding(horizontal = 14.dp),
                                        contentAlignment = Alignment.CenterEnd
                                    ) {
                                        Text(
                                            text = prediction.secondText,
                                            color = palette.highText,
                                            fontSize = if (isTablet) 24.sp else 20.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("L --%", color = palette.textSubtle, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                    Text("${progressRatioInt(stats.total)}% sẵn sàng", color = palette.textMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                    Text("--% H", color = palette.textSubtle, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(2.dp)
                                    .align(Alignment.Center)
                                    .background(Color(0x70000000))
                            )
                        }
                    }
                    footerStrip()
                }

                ResultStyle.CARDS -> {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = popScale.value
                                scaleY = popScale.value
                            }
                            .padding(horizontal = if (isTablet) 18.dp else 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.lowSoft)
                                .border(if (lLeads) 2.dp else 1.dp, if (lLeads) palette.low else palette.border, RoundedCornerShape(12.dp))
                                .padding(horizontal = if (isTablet) 18.dp else 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("L · Thấp", color = palette.lowTop, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = palette.fontFamily)
                                Text(
                                    text = if (lLeads) "Cao hơn +$delta%" else "${stats.lowCount} phiên",
                                    color = palette.textMuted,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Text(
                                text = prediction?.firstText ?: "--%",
                                color = if (prediction != null) palette.lowTop else palette.textSubtle,
                                fontSize = if (isTablet) 36.sp else 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.highSoft)
                                .border(if (hLeads) 2.dp else 1.dp, if (hLeads) palette.high else palette.border, RoundedCornerShape(12.dp))
                                .padding(horizontal = if (isTablet) 18.dp else 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = prediction?.secondText ?: "--%",
                                color = if (prediction != null) palette.highTop else palette.textSubtle,
                                fontSize = if (isTablet) 36.sp else 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                            Column(horizontalAlignment = Alignment.End) {
                                Text("H · Cao", color = palette.highTop, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = palette.fontFamily)
                                Text(
                                    text = if (errorText != null) "Thiếu phiên" else if (hLeads) "Cao hơn +$delta%" else "${stats.highCount} phiên",
                                    color = palette.textMuted,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                    footerStrip()
                }

                ResultStyle.HERO -> {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = popScale.value
                                scaleY = popScale.value
                            }
                            .padding(horizontal = if (isTablet) 24.dp else 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (isTablet) 20.dp else 12.dp)
                    ) {
                        Column(
                            modifier = Modifier.width(if (isTablet) 144.dp else 86.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(palette.low))
                                Text(
                                    text = if (isTablet && lLeads) "L · Cao hơn" else "L · Thấp",
                                    color = if (lLeads) palette.lowTop else palette.textMuted,
                                    fontSize = if (isTablet) 12.sp else 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = palette.fontFamily,
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = prediction?.firstText ?: "--%",
                                color = if (prediction != null) palette.lowTop else palette.textSubtle,
                                fontSize = if (isTablet) 42.sp else 30.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 1
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = statusText,
                                color = if (errorText != null) palette.highTop else palette.textMuted,
                                fontSize = if (isTablet) 12.sp else 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = palette.fontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            ResultGaugeBar(
                                palette = palette,
                                prediction = prediction,
                                isThinking = false,
                                thinkingStep = thinkingStep,
                                isReady = isReady,
                                lowRatio = lowRatio,
                                progress = progress,
                                barHeight = if (isTablet) 18.dp else 14.dp
                            )
                        }

                        Column(
                            modifier = Modifier.width(if (isTablet) 144.dp else 86.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = if (isTablet && hLeads) "Cao hơn · H" else "H · Cao",
                                    color = if (hLeads) palette.highTop else palette.textMuted,
                                    fontSize = if (isTablet) 12.sp else 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = palette.fontFamily,
                                    maxLines = 1
                                )
                                Box(Modifier.size(8.dp).clip(CircleShape).background(palette.high))
                            }
                            Text(
                                text = prediction?.secondText ?: "--%",
                                color = if (prediction != null) palette.highTop else palette.textSubtle,
                                fontSize = if (isTablet) 42.sp else 30.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 1
                            )
                        }
                    }
                    footerStrip()
                }
            }
        }
    }
}
