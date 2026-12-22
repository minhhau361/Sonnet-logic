package com.sonnetlogic.app.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonnetlogic.app.model.ButtonStyle

@Composable
fun StyledButton(
    label: String,
    subLabel: String?,
    bg: Color,
    lip: Color,
    textColor: Color,
    height: Dp,
    buttonStyle: ButtonStyle,
    enabled: Boolean = true,
    animate: Boolean = true,
    fontFamily: FontFamily = FontFamily.SansSerif,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val hasLip = buttonStyle == ButtonStyle.THREED || buttonStyle == ButtonStyle.PILL
    val lipHeight = if (hasLip) 5.dp else 0.dp
    val pressOffsetTarget = if (pressed && enabled && hasLip) 4.dp else 0.dp
    val animatedPressOffset by animateDpAsState(pressOffsetTarget, tween(60), label = "btnPress")
    val pressOffset = if (animate) animatedPressOffset else pressOffsetTarget

    val shape = when (buttonStyle) {
        ButtonStyle.PILL -> CircleShape
        else -> RoundedCornerShape(11.dp)
    }
    val alpha = if (enabled) 1f else 0.48f
    val isOutline = buttonStyle == ButtonStyle.OUTLINE
    val faceBg = if (isOutline) bg.copy(alpha = 0.14f) else bg.copy(alpha = alpha)
    val faceText = if (isOutline) bg.copy(alpha = alpha) else textColor.copy(alpha = alpha)
    val faceBorder = if (isOutline) bg.copy(alpha = alpha) else Color(0x28FFFFFF)

    Box(
        modifier = modifier
            .height(height + lipHeight)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
    ) {
        if (hasLip) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
                    .align(Alignment.BottomCenter)
                    .clip(shape)
                    .background(lip.copy(alpha = alpha))
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = pressOffset)
                .clip(shape)
                .background(faceBg)
                .border(if (isOutline) 2.dp else 1.dp, faceBorder, shape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = label,
                    color = faceText,
                    fontSize = if (subLabel != null) 16.sp else 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = fontFamily,
                    maxLines = 1
                )
                if (subLabel != null) {
                    Text(
                        text = subLabel,
                        color = faceText.copy(alpha = 0.78f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = fontFamily,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
