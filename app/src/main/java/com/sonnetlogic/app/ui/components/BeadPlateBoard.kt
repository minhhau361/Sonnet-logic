package com.sonnetlogic.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonnetlogic.app.logic.RoadLogic
import com.sonnetlogic.app.logic.Token
import com.sonnetlogic.app.model.BoardSize
import com.sonnetlogic.app.model.BoardStyle
import com.sonnetlogic.app.ui.theme.AppPalette
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

@Composable
fun BeadPlateBoard(
    palette: AppPalette,
    tokens: List<Token>,
    boardSize: BoardSize,
    boardStyle: BoardStyle,
    showIndex: Boolean,
    animate: Boolean,
    modifier: Modifier = Modifier
) {
    val data = remember(tokens) { RoadLogic.buildBeadPlate(tokens) }
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val shape = RoundedCornerShape(palette.cardRadius)
    val latest = data.cells.lastOrNull()
    val lineColor = boardGridColor(palette, boardStyle)

    Column(
        modifier = modifier
            .clip(shape)
            .background(palette.surface)
            .border(if (boardStyle == BoardStyle.BORDERED) 1.5.dp else 1.dp, palette.border, shape)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Bảng Hạt · Bead Plate",
                color = palette.text,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = palette.fontFamily,
                maxLines = 1
            )
            Text(
                text = if (latest != null) "#${latest.sessionIndex} ${latest.token.name}" else "0 phiên",
                color = if (latest == null) palette.textSubtle
                else if (latest.token == Token.L) palette.lowTop else palette.highTop,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                maxLines = 1
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(if (boardStyle == BoardStyle.MINIMAL) Color.Transparent else palette.gridBg)
                .then(
                    if (boardStyle == BoardStyle.MINIMAL) {
                        Modifier
                    } else {
                        Modifier.border(1.dp, palette.border, RoundedCornerShape(8.dp))
                    }
                ),
            contentAlignment = Alignment.CenterStart
        ) {
            val cellDp = if (boardSize == BoardSize.AUTO) {
                val h = floor((maxHeight.value - 4f) / RoadLogic.ROAD_ROWS)
                max(18f, min(46f, h)).dp
            } else {
                boardSize.cellDp
            }
            val cellPx = with(density) { cellDp.toPx() }
            val minCols = max(16, floor(maxWidth.value / cellDp.value).toInt())
            val totalCols = max(minCols, data.columns + 2)
            val totalW = cellDp * totalCols
            val totalH = cellDp * RoadLogic.ROAD_ROWS

            LaunchedEffect(data.cells.size, cellPx) {
                if (latest != null) {
                    val targetPx = ((latest.col + 2) * cellPx - with(density) { maxWidth.toPx() }).toInt()
                    if (targetPx > scrollState.value) {
                        if (animate) scrollState.animateScrollTo(targetPx)
                        else scrollState.scrollTo(targetPx)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .horizontalScroll(scrollState)
                    .width(totalW)
                    .height(totalH)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (boardStyle != BoardStyle.MINIMAL) {
                        val strokeW = if (boardStyle == BoardStyle.BORDERED) 1.6f else 1f
                        for (c in 0..totalCols) {
                            val x = c * cellPx
                            drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeW)
                        }
                        for (r in 0..RoadLogic.ROAD_ROWS) {
                            val y = r * cellPx
                            drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeW)
                        }
                    }
                }

                val beadDp = cellDp * 0.78f
                val showBadge = showIndex && cellDp >= 26.dp
                data.cells.forEach { cell ->
                    val isLow = cell.token == Token.L
                    val isOutline = boardStyle == BoardStyle.MINIMAL || boardStyle == BoardStyle.BORDERED
                    Box(
                        modifier = Modifier
                            .offset(x = cellDp * cell.col, y = cellDp * cell.row)
                            .size(cellDp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(beadDp)
                                .clip(CircleShape)
                                .then(
                                    if (boardStyle == BoardStyle.FILLED || palette.forceNoMotion) {
                                        Modifier.background(if (isLow) palette.low else palette.high)
                                    } else {
                                        Modifier.background(
                                            Brush.radialGradient(
                                                listOf(
                                                    if (isLow) palette.lowTop else palette.highTop,
                                                    if (isLow) palette.low else palette.high,
                                                    if (isLow) palette.lowLip else palette.highLip
                                                )
                                            )
                                        )
                                    }
                                )
                                .then(
                                    if (isOutline) {
                                        Modifier.border(1.8.dp, Color(0x66FFFFFF), CircleShape)
                                    } else {
                                        Modifier
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cell.token.name,
                                color = if (isLow) palette.lowText else palette.highText,
                                fontSize = max(9f, cellDp.value * 0.36f).sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = palette.fontFamily
                            )
                            if (showBadge) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(palette.surface)
                                        .padding(horizontal = 2.dp)
                                ) {
                                    Text(
                                        text = "${cell.sessionIndex}",
                                        color = palette.text,
                                        fontSize = 6.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
