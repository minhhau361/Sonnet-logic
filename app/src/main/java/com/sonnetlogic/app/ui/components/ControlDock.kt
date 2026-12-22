package com.sonnetlogic.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.sonnetlogic.app.model.AppSettings
import com.sonnetlogic.app.model.ButtonLayout
import com.sonnetlogic.app.ui.theme.AppPalette

@Composable
fun ControlDock(
    palette: AppPalette,
    settings: AppSettings,
    isTablet: Boolean,
    hasTokens: Boolean,
    hasClearable: Boolean,
    isThinking: Boolean,
    animate: Boolean,
    onAddLow: () -> Unit,
    onAddHigh: () -> Unit,
    onUndo: () -> Unit,
    onClear: () -> Unit,
    onPredict: () -> Unit
) {
    val shape = RoundedCornerShape(palette.cardRadius)
    val useTabletRow = when (settings.buttonLayout) {
        ButtonLayout.TABLET -> true
        ButtonLayout.PHONE, ButtonLayout.REVERSE -> false
        ButtonLayout.AUTO -> isTablet
    }
    val reversed = settings.buttonLayout == ButtonLayout.REVERSE

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.surface)
            .border(1.dp, palette.border, shape)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        if (useTabletRow) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StyledButton(
                    label = "Thêm L", subLabel = "Thấp",
                    bg = palette.low, lip = palette.lowLip, textColor = palette.lowText,
                    height = settings.buttonHeight.tabletDp, buttonStyle = settings.buttonStyle,
                    enabled = !isThinking, animate = animate, fontFamily = palette.fontFamily,
                    onClick = onAddLow, modifier = Modifier.weight(2.8f)
                )
                StyledButton(
                    label = "Hoàn tác", subLabel = null,
                    bg = palette.neutralBtn, lip = palette.neutralLip, textColor = palette.neutralText,
                    height = settings.buttonHeight.tabletDp, buttonStyle = settings.buttonStyle,
                    enabled = hasTokens && !isThinking, animate = animate, fontFamily = palette.fontFamily,
                    onClick = onUndo, modifier = Modifier.weight(1.8f)
                )
                StyledButton(
                    label = if (isThinking) "Đang nghĩ" else "Dự đoán", subLabel = null,
                    bg = palette.accent, lip = palette.accentLip, textColor = palette.accentText,
                    height = settings.buttonHeight.tabletDp, buttonStyle = settings.buttonStyle,
                    enabled = !isThinking, animate = animate, fontFamily = palette.fontFamily,
                    onClick = onPredict, modifier = Modifier.weight(2.3f)
                )
                StyledButton(
                    label = "Xóa", subLabel = null,
                    bg = palette.neutralBtn, lip = palette.neutralLip, textColor = palette.neutralText,
                    height = settings.buttonHeight.tabletDp, buttonStyle = settings.buttonStyle,
                    enabled = hasClearable, animate = animate, fontFamily = palette.fontFamily,
                    onClick = onClear, modifier = Modifier.weight(1.5f)
                )
                StyledButton(
                    label = "Thêm H", subLabel = "Cao",
                    bg = palette.high, lip = palette.highLip, textColor = palette.highText,
                    height = settings.buttonHeight.tabletDp, buttonStyle = settings.buttonStyle,
                    enabled = !isThinking, animate = animate, fontFamily = palette.fontFamily,
                    onClick = onAddHigh, modifier = Modifier.weight(2.8f)
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val lowBtn: @Composable (Modifier) -> Unit = { m ->
                    StyledButton(
                        label = "Thêm L", subLabel = "Thấp",
                        bg = palette.low, lip = palette.lowLip, textColor = palette.lowText,
                        height = settings.buttonHeight.primaryDp, buttonStyle = settings.buttonStyle,
                        enabled = !isThinking, animate = animate, fontFamily = palette.fontFamily,
                        onClick = onAddLow, modifier = m
                    )
                }
                val highBtn: @Composable (Modifier) -> Unit = { m ->
                    StyledButton(
                        label = "Thêm H", subLabel = "Cao",
                        bg = palette.high, lip = palette.highLip, textColor = palette.highText,
                        height = settings.buttonHeight.primaryDp, buttonStyle = settings.buttonStyle,
                        enabled = !isThinking, animate = animate, fontFamily = palette.fontFamily,
                        onClick = onAddHigh, modifier = m
                    )
                }
                if (reversed) {
                    highBtn(Modifier.weight(1f))
                    lowBtn(Modifier.weight(1f))
                } else {
                    lowBtn(Modifier.weight(1f))
                    highBtn(Modifier.weight(1f))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StyledButton(
                    label = "Hoàn tác", subLabel = null,
                    bg = palette.neutralBtn, lip = palette.neutralLip, textColor = palette.neutralText,
                    height = settings.buttonHeight.secondaryDp, buttonStyle = settings.buttonStyle,
                    enabled = hasTokens && !isThinking, animate = animate, fontFamily = palette.fontFamily,
                    onClick = onUndo, modifier = Modifier.weight(1.2f)
                )
                StyledButton(
                    label = "Xóa", subLabel = null,
                    bg = palette.neutralBtn, lip = palette.neutralLip, textColor = palette.neutralText,
                    height = settings.buttonHeight.secondaryDp, buttonStyle = settings.buttonStyle,
                    enabled = hasClearable, animate = animate, fontFamily = palette.fontFamily,
                    onClick = onClear, modifier = Modifier.weight(0.9f)
                )
                StyledButton(
                    label = if (isThinking) "Đang nghĩ..." else "Dự đoán", subLabel = null,
                    bg = palette.accent, lip = palette.accentLip, textColor = palette.accentText,
                    height = settings.buttonHeight.secondaryDp, buttonStyle = settings.buttonStyle,
                    enabled = !isThinking, animate = animate, fontFamily = palette.fontFamily,
                    onClick = onPredict, modifier = Modifier.weight(1.5f)
                )
            }
        }
    }
}
