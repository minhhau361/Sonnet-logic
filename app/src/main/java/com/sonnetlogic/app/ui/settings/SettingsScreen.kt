package com.sonnetlogic.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonnetlogic.app.model.AnimationStyle
import com.sonnetlogic.app.model.AppIconStyle
import com.sonnetlogic.app.model.AppSettings
import com.sonnetlogic.app.model.BoardRatio
import com.sonnetlogic.app.model.BoardSize
import com.sonnetlogic.app.model.BoardStyle
import com.sonnetlogic.app.model.ButtonHeight
import com.sonnetlogic.app.model.ButtonLayout
import com.sonnetlogic.app.model.ButtonPosition
import com.sonnetlogic.app.model.ButtonStyle
import com.sonnetlogic.app.model.LaunchAnimStyle
import com.sonnetlogic.app.model.ResultHeight
import com.sonnetlogic.app.model.ResultStyle
import com.sonnetlogic.app.model.SpacingDensity
import com.sonnetlogic.app.model.ThinkingAnimStyle
import com.sonnetlogic.app.ui.components.AppIconMark
import com.sonnetlogic.app.ui.components.StyledButton
import com.sonnetlogic.app.ui.components.ThinkingVisualView
import com.sonnetlogic.app.ui.theme.ALL_PALETTES
import com.sonnetlogic.app.ui.theme.AppPalette
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    palette: AppPalette,
    settings: AppSettings,
    effectiveAnimations: Boolean,
    onChange: (AppSettings) -> Unit,
    onPreviewSplash: () -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
    var subTab by remember { mutableIntStateOf(0) }
    val scroll = rememberScrollState()

    Column(modifier = modifier) {
        // Sub-tabs bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Theme (14)", "Bố cục", "Style", "Mở app & Icon").forEachIndexed { idx, label ->
                val active = subTab == idx
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) palette.accent else palette.surface)
                        .border(1.dp, if (active) palette.accent else palette.border, RoundedCornerShape(8.dp))
                        .clickable { subTab = idx }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = label,
                        color = if (active) palette.accentText else palette.textMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = palette.fontFamily,
                        maxLines = 1
                    )
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = palette.border)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scroll)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = when (subTab) {
                        0 -> "Chọn giao diện (14 theme)"
                        1 -> "Bố cục & Kích thước"
                        2 -> "Style hiển thị"
                        else -> "Mở app & Icon APK"
                    },
                    color = palette.text,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = palette.fontFamily
                )
                StyledButton(
                    label = "Mặc định", subLabel = null,
                    bg = palette.neutralBtn, lip = palette.neutralLip, textColor = palette.neutralText,
                    height = 32.dp, buttonStyle = settings.buttonStyle,
                    animate = effectiveAnimations, fontFamily = palette.fontFamily,
                    onClick = onResetDefaults, modifier = Modifier.width(96.dp)
                )
            }

            when (subTab) {
                0 -> {
                    ALL_PALETTES.forEach { p ->
                        val active = settings.themeId == p.id
                        val shape = RoundedCornerShape(12.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(p.surface)
                                .border(if (active) 2.dp else 1.dp, if (active) p.accent else p.border, shape)
                                .clickable { onChange(settings.copy(themeId = p.id)) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(Modifier.size(16.dp).clip(CircleShape).background(p.low))
                                Box(Modifier.size(16.dp).clip(CircleShape).background(p.high))
                                Box(Modifier.size(16.dp).clip(CircleShape).background(p.accent))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(p.name, color = p.text, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = p.fontFamily)
                                    Text(
                                        text = if (active) "· Đang dùng" else "· ${p.subtitle}",
                                        color = if (active) p.accent else p.textMuted,
                                        fontSize = 11.sp,
                                        fontFamily = p.fontFamily
                                    )
                                }
                                Text(p.description, color = p.textMuted, fontSize = 11.sp, fontFamily = p.fontFamily)
                            }
                        }
                    }
                }

                1 -> {
                    SettingsCard(palette) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Tỉ lệ giao diện UI/UX", color = palette.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, fontFamily = palette.fontFamily)
                                Text("${(settings.uiScale * 100).roundToInt()}%", color = palette.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            }
                            Slider(
                                value = settings.uiScale,
                                onValueChange = { onChange(settings.copy(uiScale = (it * 20f).roundToInt() / 20f)) },
                                valueRange = 0.85f..1.15f,
                                steps = 5,
                                colors = SliderDefaults.colors(
                                    thumbColor = palette.accent,
                                    activeTrackColor = palette.accent,
                                    inactiveTrackColor = palette.gridBg
                                )
                            )
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        OptionRow(palette, "Mật độ khoảng cách", SpacingDensity.entries, settings.spacingDensity, { it.label }) {
                            onChange(settings.copy(spacingDensity = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        OptionRow(palette, "Vị trí cụm nút", ButtonPosition.entries, settings.buttonPosition, { it.label }) {
                            onChange(settings.copy(buttonPosition = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        OptionRow(palette, "Bố cục nút", ButtonLayout.entries, settings.buttonLayout, { it.label }) {
                            onChange(settings.copy(buttonLayout = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        OptionRow(palette, "Chiều cao nút", ButtonHeight.entries, settings.buttonHeight, { it.label }) {
                            onChange(settings.copy(buttonHeight = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        OptionRow(palette, "Chiều cao vùng Kết quả", ResultHeight.entries, settings.resultHeight, { it.label }) {
                            onChange(settings.copy(resultHeight = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        OptionRow(palette, "Tỷ lệ 2 bảng cầu", BoardRatio.entries, settings.boardRatio, { it.label }) {
                            onChange(settings.copy(boardRatio = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        OptionRow(palette, "Kích thước ô bảng", BoardSize.entries, settings.boardSize, { it.label }) {
                            onChange(settings.copy(boardSize = it))
                        }
                    }

                    SettingsCard(palette) {
                        ToggleItem(palette, "Hiển thị Bảng Đường Rồng", settings.showBigRoad) {
                            onChange(settings.copy(showBigRoad = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        ToggleItem(palette, "Hiển thị Bảng Hạt", settings.showBeadPlate) {
                            onChange(settings.copy(showBeadPlate = it))
                        }
                    }
                }

                2 -> {
                    SettingsCard(palette) {
                        OptionGrid(palette, "Style tỷ lệ dự đoán (8 kiểu)", ResultStyle.entries, settings.resultStyle, 4, { it.label }) {
                            onChange(settings.copy(resultStyle = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        OptionRow(palette, "Style nút bấm", ButtonStyle.entries, settings.buttonStyle, { it.label }) {
                            onChange(settings.copy(buttonStyle = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        OptionRow(palette, "Style bảng cầu", BoardStyle.entries, settings.boardStyle, { it.label }) {
                            onChange(settings.copy(boardStyle = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        OptionRow(palette, "Style animation", AnimationStyle.entries, settings.animationStyle, { it.label }) {
                            onChange(settings.copy(animationStyle = it))
                        }
                    }

                    SettingsCard(palette) {
                        ToggleItem(palette, "Bật hiệu ứng chuyển động", settings.animations) {
                            onChange(settings.copy(animations = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        ToggleItem(palette, "Giả lập thinking (mô phỏng suy nghĩ)", settings.simulateThinking) {
                            onChange(settings.copy(simulateThinking = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        OptionGrid(palette, "Style animation thinking (6 kiểu)", ThinkingAnimStyle.entries, settings.thinkingAnimStyle, 3, { it.label }) {
                            onChange(settings.copy(thinkingAnimStyle = it))
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Xem trước animation thinking đang chọn",
                                color = palette.textMuted,
                                fontSize = 11.sp,
                                fontFamily = palette.fontFamily
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(74.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.gridBg)
                                    .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                ThinkingVisualView(
                                    palette = palette,
                                    style = settings.thinkingAnimStyle,
                                    stepText = "Đang đối chiếu bệt & đuôi rồng...",
                                    stepIndex = 1,
                                    animate = effectiveAnimations
                                )
                            }
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        ToggleItem(palette, "Hiển thị số thứ tự trên hạt", settings.showBeadIndex) {
                            onChange(settings.copy(showBeadIndex = it))
                        }
                    }
                }

                else -> {
                    SettingsCard(palette) {
                        OptionRow(palette, "Animation lúc mở app", LaunchAnimStyle.entries, settings.launchAnimStyle, { it.label }) {
                            onChange(settings.copy(launchAnimStyle = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Chạy thử animation mở app",
                                color = palette.textMuted,
                                fontSize = 12.sp,
                                fontFamily = palette.fontFamily
                            )
                            StyledButton(
                                label = "Xem thử", subLabel = null,
                                bg = palette.accent, lip = palette.accentLip, textColor = palette.accentText,
                                height = 34.dp, buttonStyle = settings.buttonStyle,
                                animate = effectiveAnimations, fontFamily = palette.fontFamily,
                                onClick = onPreviewSplash, modifier = Modifier.width(102.dp)
                            )
                        }
                    }

                    SettingsCard(palette) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Style icon APK (màn hình chính Android)",
                                color = palette.text,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = palette.fontFamily
                            )
                            Text(
                                text = "Chuyển icon thật qua activity-alias trên Android; launcher có thể mất vài giây để cập nhật.",
                                color = palette.textMuted,
                                fontSize = 11.sp,
                                fontFamily = palette.fontFamily
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AppIconStyle.entries.forEach { iconOpt ->
                                    val active = settings.appIconStyle == iconOpt
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (active) palette.accent.copy(alpha = 0.14f) else palette.gridBg)
                                            .border(if (active) 2.dp else 1.dp, if (active) palette.accent else palette.border, RoundedCornerShape(10.dp))
                                            .clickable { onChange(settings.copy(appIconStyle = iconOpt)) }
                                            .padding(vertical = 10.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        AppIconMark(
                                            iconStyle = iconOpt,
                                            size = 40.dp,
                                            cornerRadius = 10.dp,
                                            borderColor = if (active) palette.accent else palette.border
                                        )
                                        Text(
                                            text = iconOpt.label,
                                            color = if (active) palette.accent else palette.textMuted,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = palette.fontFamily,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
