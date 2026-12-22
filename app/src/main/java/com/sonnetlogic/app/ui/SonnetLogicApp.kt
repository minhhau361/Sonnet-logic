package com.sonnetlogic.app.ui

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.sonnetlogic.app.data.applyAppIconAlias
import com.sonnetlogic.app.data.loadSettings
import com.sonnetlogic.app.data.loadTokens
import com.sonnetlogic.app.data.saveSettings
import com.sonnetlogic.app.data.saveTokens
import com.sonnetlogic.app.logic.Prediction
import com.sonnetlogic.app.logic.PredictionEngine
import com.sonnetlogic.app.logic.RoadLogic
import com.sonnetlogic.app.logic.Token
import com.sonnetlogic.app.model.AnimationStyle
import com.sonnetlogic.app.model.AppSettings
import com.sonnetlogic.app.model.ButtonPosition
import com.sonnetlogic.app.model.LaunchAnimStyle
import com.sonnetlogic.app.ui.components.BeadPlateBoard
import com.sonnetlogic.app.ui.components.BigRoadBoard
import com.sonnetlogic.app.ui.components.ControlDock
import com.sonnetlogic.app.ui.components.HistoryBeadStrip
import com.sonnetlogic.app.ui.components.LaunchSplashOverlay
import com.sonnetlogic.app.ui.components.ResultStageView
import com.sonnetlogic.app.ui.components.StyledButton
import com.sonnetlogic.app.ui.components.THINKING_STEPS
import com.sonnetlogic.app.ui.components.TopHeaderBar
import com.sonnetlogic.app.ui.settings.SettingsScreen
import com.sonnetlogic.app.ui.theme.paletteFor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SonnetLogicRoot() {
    val context = LocalContext.current
    val view = LocalView.current
    val baseDensity = LocalDensity.current
    val scope = rememberCoroutineScope()

    var settings by remember { mutableStateOf(loadSettings(context)) }
    var tokens by remember { mutableStateOf(loadTokens(context)) }
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Board, 1 = Settings
    var prediction by remember { mutableStateOf<Prediction?>(null) }
    var resultKey by remember { mutableIntStateOf(0) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var isThinking by remember { mutableStateOf(false) }
    var thinkingStep by remember { mutableIntStateOf(0) }
    var showSplash by remember { mutableStateOf(settings.launchAnimStyle != LaunchAnimStyle.NONE) }
    var splashNonce by remember { mutableIntStateOf(0) }

    val palette = paletteFor(settings.themeId)
    val effectiveAnimations = settings.animations &&
        !palette.forceNoMotion &&
        settings.animationStyle != AnimationStyle.INSTANT
    val stats = remember(tokens) { RoadLogic.computeStats(tokens) }

    // Adapt status & navigation bar icon color for light/dark themes
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = palette.isLight
        controller.isAppearanceLightNavigationBars = palette.isLight
    }

    fun updateSettings(next: AppSettings) {
        val iconChanged = next.appIconStyle != settings.appIconStyle
        settings = next
        saveSettings(context, next)
        if (iconChanged) {
            applyAppIconAlias(context, next.appIconStyle)
        }
    }

    fun triggerSplashPreview() {
        if (settings.launchAnimStyle == LaunchAnimStyle.NONE) {
            updateSettings(settings.copy(launchAnimStyle = LaunchAnimStyle.RING))
        }
        splashNonce += 1
        showSplash = true
    }

    fun appendToken(token: Token) {
        if (isThinking) return
        val next = tokens + token
        tokens = next
        errorText = null
        saveTokens(context, next)
    }

    fun undoToken() {
        if (isThinking || tokens.isEmpty()) return
        val next = tokens.dropLast(1)
        tokens = next
        errorText = null
        saveTokens(context, next)
    }

    fun clearAll() {
        isThinking = false
        tokens = emptyList()
        prediction = null
        errorText = null
        saveTokens(context, emptyList())
    }

    fun runPredict() {
        if (isThinking) return
        if (tokens.size < PredictionEngine.MIN_SESSIONS) {
            prediction = null
            errorText = "Cần ít nhất ${PredictionEngine.MIN_SESSIONS} phiên (${tokens.size}/${PredictionEngine.MIN_SESSIONS})."
            resultKey += 1
            return
        }
        errorText = null
        if (settings.simulateThinking) {
            isThinking = true
            thinkingStep = 0
            scope.launch {
                repeat(THINKING_STEPS.size) { idx ->
                    thinkingStep = idx
                    delay(500L)
                }
                prediction = PredictionEngine.predict(tokens.map { it.name })
                resultKey += 1
                isThinking = false
            }
        } else {
            prediction = PredictionEngine.predict(tokens.map { it.name })
            resultKey += 1
        }
    }

    val scaledDensity = remember(baseDensity, settings.uiScale) {
        Density(
            density = baseDensity.density * settings.uiScale,
            fontScale = baseDensity.fontScale * settings.uiScale
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        CompositionLocalProvider(LocalDensity provides scaledDensity) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
            ) {
                TopHeaderBar(
                    palette = palette,
                    iconStyle = settings.appIconStyle,
                    activeTab = activeTab,
                    onSelectTab = { activeTab = it }
                )

                if (activeTab == 1) {
                    SettingsScreen(
                        palette = palette,
                        settings = settings,
                        effectiveAnimations = effectiveAnimations,
                        onChange = { updateSettings(it) },
                        onPreviewSplash = { triggerSplashPreview() },
                        onResetDefaults = {
                            val prevIcon = settings.appIconStyle
                            val def = AppSettings()
                            updateSettings(def)
                            if (prevIcon != def.appIconStyle) {
                                applyAppIconAlias(context, def.appIconStyle)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                } else {
                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(
                                horizontal = settings.spacingDensity.padDp,
                                vertical = settings.spacingDensity.gapDp
                            )
                    ) {
                        val isTablet = maxWidth >= 600.dp
                        val bothHidden = !settings.showBigRoad && !settings.showBeadPlate
                        val gap = settings.spacingDensity.gapDp

                        val controlDock: @Composable () -> Unit = {
                            ControlDock(
                                palette = palette,
                                settings = settings,
                                isTablet = isTablet,
                                hasTokens = tokens.isNotEmpty(),
                                hasClearable = tokens.isNotEmpty() || prediction != null || errorText != null,
                                isThinking = isThinking,
                                animate = effectiveAnimations,
                                onAddLow = { appendToken(Token.L) },
                                onAddHigh = { appendToken(Token.H) },
                                onUndo = { undoToken() },
                                onClear = { clearAll() },
                                onPredict = { runPredict() }
                            )
                        }

                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(gap)
                        ) {
                            ResultStageView(
                                palette = palette,
                                prediction = prediction,
                                errorText = errorText,
                                isThinking = isThinking,
                                thinkingStep = thinkingStep,
                                thinkingAnimStyle = settings.thinkingAnimStyle,
                                stats = stats,
                                resultStyle = settings.resultStyle,
                                resultHeight = settings.resultHeight,
                                resultKey = resultKey,
                                animStyle = settings.animationStyle,
                                animate = effectiveAnimations,
                                isTablet = isTablet
                            )

                            if (settings.buttonPosition == ButtonPosition.TOP) {
                                controlDock()
                            }

                            HistoryBeadStrip(
                                palette = palette,
                                tokens = tokens,
                                showIndex = settings.showBeadIndex,
                                animate = effectiveAnimations,
                                compact = !bothHidden && settings.showBigRoad && settings.showBeadPlate
                            )

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(gap)
                            ) {
                                if (settings.showBigRoad) {
                                    val w = if (settings.showBeadPlate) settings.boardRatio.dragonWeight else 1f
                                    BigRoadBoard(
                                        palette = palette,
                                        tokens = tokens,
                                        boardSize = settings.boardSize,
                                        boardStyle = settings.boardStyle,
                                        animate = effectiveAnimations,
                                        modifier = Modifier
                                            .weight(w)
                                            .fillMaxWidth()
                                    )
                                }
                                if (settings.showBeadPlate) {
                                    val w = if (settings.showBigRoad) settings.boardRatio.beadWeight else 1f
                                    BeadPlateBoard(
                                        palette = palette,
                                        tokens = tokens,
                                        boardSize = settings.boardSize,
                                        boardStyle = settings.boardStyle,
                                        showIndex = settings.showBeadIndex,
                                        animate = effectiveAnimations,
                                        modifier = Modifier
                                            .weight(w)
                                            .fillMaxWidth()
                                    )
                                }
                                if (bothHidden) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(palette.cardRadius))
                                            .background(palette.surface)
                                            .border(1.dp, palette.border, RoundedCornerShape(palette.cardRadius)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(
                                                text = "Cả Bảng Đường Rồng và Bảng Hạt đang tắt.",
                                                color = palette.textMuted,
                                                fontSize = 13.sp,
                                                fontFamily = palette.fontFamily
                                            )
                                            StyledButton(
                                                label = "Mở Cài đặt",
                                                subLabel = null,
                                                bg = palette.neutralBtn,
                                                lip = palette.neutralLip,
                                                textColor = palette.neutralText,
                                                height = 42.dp,
                                                buttonStyle = settings.buttonStyle,
                                                animate = effectiveAnimations,
                                                fontFamily = palette.fontFamily,
                                                onClick = { activeTab = 1 },
                                                modifier = Modifier.width(140.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            if (settings.buttonPosition == ButtonPosition.BOTTOM) {
                                controlDock()
                            }

                            Text(
                                text = "Chỉ dùng để kiểm chứng logic · Không phải AI · Không đảm bảo thắng cược",
                                color = palette.textSubtle,
                                fontSize = 10.sp,
                                fontFamily = palette.fontFamily,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        if (showSplash && settings.launchAnimStyle != LaunchAnimStyle.NONE) {
            LaunchSplashOverlay(
                key = splashNonce,
                palette = palette,
                launchStyle = settings.launchAnimStyle,
                iconStyle = settings.appIconStyle,
                onDone = { showSplash = false }
            )
        }
    }
}
