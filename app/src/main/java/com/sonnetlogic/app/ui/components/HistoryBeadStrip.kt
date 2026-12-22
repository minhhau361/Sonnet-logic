package com.sonnetlogic.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonnetlogic.app.logic.Token
import com.sonnetlogic.app.ui.theme.AppPalette
import kotlin.math.max

private const val MAX_HISTORY_BEADS = 15

@Composable
fun HistoryBeadStrip(
    palette: AppPalette,
    tokens: List<Token>,
    showIndex: Boolean,
    animate: Boolean,
    compact: Boolean
) {
    val visibleTokens = remember(tokens) { tokens.takeLast(MAX_HISTORY_BEADS) }
    val startIdx = max(0, tokens.size - visibleTokens.size)
    val listState = rememberLazyListState()
    var selectedGlobalIdx by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(visibleTokens.size) {
        if (visibleTokens.isNotEmpty()) {
            if (animate) listState.animateScrollToItem(visibleTokens.lastIndex)
            else listState.scrollToItem(visibleTokens.lastIndex)
        }
    }

    val activeGlobalIdx = selectedGlobalIdx?.takeIf { it in startIdx until tokens.size }
        ?: tokens.lastIndex.takeIf { it >= 0 }
    val beadSize = if (compact) 30.dp else 34.dp
    val shape = RoundedCornerShape(palette.cardRadius)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.surface)
            .border(1.dp, palette.border, shape)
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
                text = if (tokens.size > MAX_HISTORY_BEADS)
                    "Lịch sử hạt · ${MAX_HISTORY_BEADS} gần nhất / ${tokens.size}"
                else "Lịch sử hạt · ${tokens.size} phiên",
                color = palette.text,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = palette.fontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (activeGlobalIdx != null) "#${activeGlobalIdx + 1} ${tokens[activeGlobalIdx].name}" else "—",
                color = when (activeGlobalIdx?.let { tokens[it] }) {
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

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(beadSize + 10.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(palette.gridBg)
                .border(1.dp, palette.border, RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (visibleTokens.isEmpty()) {
                Text(
                    text = "Nhấn Thêm L hoặc Thêm H để ghi tối đa 15 hạt gần nhất",
                    color = palette.textSubtle,
                    fontSize = 11.sp,
                    fontFamily = palette.fontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                LazyRow(
                    state = listState,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    itemsIndexed(visibleTokens) { idx, token ->
                        val globalIdx = startIdx + idx
                        val isLow = token == Token.L
                        val isSelected = selectedGlobalIdx == globalIdx
                        Box(
                            modifier = Modifier
                                .size(beadSize)
                                .clip(CircleShape)
                                .then(
                                    if (palette.forceNoMotion) {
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
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) palette.accent else Color(0x33000000),
                                    shape = CircleShape
                                )
                                .clickable {
                                    selectedGlobalIdx = if (selectedGlobalIdx == globalIdx) null else globalIdx
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = token.name,
                                color = if (isLow) palette.lowText else palette.highText,
                                fontSize = if (compact) 11.sp else 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = palette.fontFamily
                            )
                            if (showIndex) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(palette.surface)
                                        .padding(horizontal = 2.dp)
                                ) {
                                    Text(
                                        text = "${globalIdx + 1}",
                                        color = palette.text,
                                        fontSize = 6.5.sp,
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
