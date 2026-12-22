package com.sonnetlogic.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonnetlogic.app.model.AppIconStyle
import com.sonnetlogic.app.model.LaunchAnimStyle
import com.sonnetlogic.app.ui.theme.AppPalette

@Composable
fun LaunchSplashOverlay(
    key: Int,
    palette: AppPalette,
    launchStyle: LaunchAnimStyle,
    iconStyle: AppIconStyle,
    onDone: () -> Unit
) {
    val progress = remember(key, launchStyle) { Animatable(0f) }

    LaunchedEffect(key, launchStyle) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1200)
        )
        onDone()
    }

    val p = progress.value
    val fadeAlpha = if (p < 0.72f) 1f else (1f - (p - 0.72f) / 0.28f).coerceIn(0f, 1f)

    if (launchStyle == LaunchAnimStyle.CURTAIN) {
        val openProgress = if (p < 0.42f) 0f else ((p - 0.42f) / 0.58f).coerceIn(0f, 1f)
        val easedOpen = 1f - (1f - openProgress) * (1f - openProgress) * (1f - openProgress)
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val halfH = maxHeight / 2f
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(halfH)
                    .align(Alignment.TopCenter)
                    .offset(y = -halfH * easedOpen)
                    .background(palette.bg)
            ) {
                HorizontalDivider(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    thickness = 1.dp,
                    color = palette.border
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(halfH)
                    .align(Alignment.BottomCenter)
                    .offset(y = halfH * easedOpen)
                    .background(palette.bg)
            ) {
                HorizontalDivider(
                    modifier = Modifier.align(Alignment.TopCenter),
                    thickness = 1.dp,
                    color = palette.border
                )
            }
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .alpha(fadeAlpha),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppIconMark(iconStyle = iconStyle, size = 68.dp, cornerRadius = 18.dp, borderColor = palette.border)
                Text(
                    text = "Sonnet Logic",
                    color = palette.text,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = palette.fontFamily
                )
            }
        }
    } else {
        val enterScale = when {
            p < 0.45f -> 0.72f + (p / 0.45f) * 0.34f
            p < 0.72f -> 1.06f - ((p - 0.45f) / 0.27f) * 0.06f
            else -> 1f + ((p - 0.72f) / 0.28f) * 0.05f
        }
        val slideOffset = if (p < 0.52f) (1f - p / 0.52f) * 26f else 0f

        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(fadeAlpha)
                .background(palette.bg),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (launchStyle == LaunchAnimStyle.RING) {
                    Box(
                        modifier = Modifier
                            .width(128.dp)
                            .height(74.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .offset(x = (-18f - slideOffset).dp)
                                .size(54.dp)
                                .graphicsLayer {
                                    scaleX = enterScale
                                    scaleY = enterScale
                                }
                                .border(8.dp, palette.low, CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .offset(x = (18f + slideOffset).dp)
                                .size(54.dp)
                                .graphicsLayer {
                                    scaleX = enterScale
                                    scaleY = enterScale
                                }
                                .clip(CircleShape)
                                .background(palette.high)
                                .border(3.dp, palette.accent, CircleShape)
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier.graphicsLayer {
                            scaleX = enterScale
                            scaleY = enterScale
                        }
                    ) {
                        AppIconMark(
                            iconStyle = iconStyle,
                            size = 76.dp,
                            cornerRadius = 18.dp,
                            borderColor = palette.border
                        )
                    }
                }

                Text(
                    text = "Sonnet Logic",
                    color = palette.text,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = palette.fontFamily
                )
            }
        }
    }
}
