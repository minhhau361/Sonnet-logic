package com.sonnetlogic.app.ui.components

import androidx.compose.ui.graphics.Color
import com.sonnetlogic.app.model.BoardStyle
import com.sonnetlogic.app.ui.theme.AppPalette

fun boardGridColor(palette: AppPalette, boardStyle: BoardStyle): Color = when (boardStyle) {
    BoardStyle.MINIMAL -> palette.gridLine.copy(alpha = 0.35f)
    BoardStyle.BORDERED -> palette.border.copy(alpha = 0.85f)
    else -> palette.gridLine
}
