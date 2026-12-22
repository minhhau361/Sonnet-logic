package com.sonnetlogic.app.data

import android.content.Context
import com.sonnetlogic.app.logic.Token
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
import com.sonnetlogic.app.model.ThemeId
import com.sonnetlogic.app.model.ThinkingAnimStyle

private const val PREFS_NAME = "sonnetlogic_prefs_v1"

private const val KEY_THEME = "theme"

private const val KEY_ANIM = "animations"

private const val KEY_ANIM_STYLE = "animation_style"

private const val KEY_BEAD_INDEX = "bead_index"

private const val KEY_BIG_ROAD = "big_road"

private const val KEY_BEAD_PLATE = "bead_plate"

private const val KEY_THINKING = "thinking"

private const val KEY_THINKING_STYLE = "thinking_anim_style"

private const val KEY_BOARD_SIZE = "board_size"

private const val KEY_BOARD_STYLE = "board_style"

private const val KEY_BOARD_RATIO = "board_ratio"

private const val KEY_RESULT_STYLE = "result_style"

private const val KEY_RESULT_HEIGHT = "result_height"

private const val KEY_BTN_STYLE = "button_style"

private const val KEY_BTN_POS = "button_position"

private const val KEY_BTN_LAYOUT = "button_layout"

private const val KEY_BTN_HEIGHT = "button_height"

private const val KEY_UI_SCALE = "ui_scale"

private const val KEY_SPACING = "spacing_density"

private const val KEY_LAUNCH_ANIM = "launch_anim_style"

private const val KEY_ICON_STYLE = "app_icon_style"

private const val KEY_HISTORY = "history"

fun loadSettings(ctx: Context): AppSettings {
    val p = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return AppSettings(
        themeId = ThemeId.fromKey(p.getString(KEY_THEME, ThemeId.ATELIER.key)),
        animations = p.getBoolean(KEY_ANIM, true),
        animationStyle = AnimationStyle.fromKey(p.getString(KEY_ANIM_STYLE, AnimationStyle.SPRING.key)),
        thinkingAnimStyle = ThinkingAnimStyle.fromKey(p.getString(KEY_THINKING_STYLE, ThinkingAnimStyle.SCANNER.key)),
        showBeadIndex = p.getBoolean(KEY_BEAD_INDEX, true),
        showBigRoad = p.getBoolean(KEY_BIG_ROAD, true),
        showBeadPlate = p.getBoolean(KEY_BEAD_PLATE, true),
        simulateThinking = p.getBoolean(KEY_THINKING, false),
        boardSize = BoardSize.fromKey(p.getString(KEY_BOARD_SIZE, BoardSize.AUTO.key)),
        boardStyle = BoardStyle.fromKey(p.getString(KEY_BOARD_STYLE, BoardStyle.CLASSIC.key)),
        boardRatio = BoardRatio.fromKey(p.getString(KEY_BOARD_RATIO, BoardRatio.BALANCED.key)),
        resultStyle = ResultStyle.fromKey(p.getString(KEY_RESULT_STYLE, ResultStyle.HERO.key)),
        resultHeight = ResultHeight.fromKey(p.getString(KEY_RESULT_HEIGHT, ResultHeight.NORMAL.key)),
        buttonStyle = ButtonStyle.fromKey(p.getString(KEY_BTN_STYLE, ButtonStyle.THREED.key)),
        buttonPosition = ButtonPosition.fromKey(p.getString(KEY_BTN_POS, ButtonPosition.BOTTOM.key)),
        buttonLayout = ButtonLayout.fromKey(p.getString(KEY_BTN_LAYOUT, ButtonLayout.AUTO.key)),
        buttonHeight = ButtonHeight.fromKey(p.getString(KEY_BTN_HEIGHT, ButtonHeight.NORMAL.key)),
        uiScale = p.getFloat(KEY_UI_SCALE, 1f).coerceIn(0.85f, 1.15f),
        spacingDensity = SpacingDensity.fromKey(p.getString(KEY_SPACING, SpacingDensity.NORMAL.key)),
        launchAnimStyle = LaunchAnimStyle.fromKey(p.getString(KEY_LAUNCH_ANIM, LaunchAnimStyle.RING.key)),
        appIconStyle = AppIconStyle.fromKey(p.getString(KEY_ICON_STYLE, AppIconStyle.OBSIDIAN.key))
    )
}

fun saveSettings(ctx: Context, s: AppSettings) {
    ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        .putString(KEY_THEME, s.themeId.key)
        .putBoolean(KEY_ANIM, s.animations)
        .putString(KEY_ANIM_STYLE, s.animationStyle.key)
        .putString(KEY_THINKING_STYLE, s.thinkingAnimStyle.key)
        .putBoolean(KEY_BEAD_INDEX, s.showBeadIndex)
        .putBoolean(KEY_BIG_ROAD, s.showBigRoad)
        .putBoolean(KEY_BEAD_PLATE, s.showBeadPlate)
        .putBoolean(KEY_THINKING, s.simulateThinking)
        .putString(KEY_BOARD_SIZE, s.boardSize.key)
        .putString(KEY_BOARD_STYLE, s.boardStyle.key)
        .putString(KEY_BOARD_RATIO, s.boardRatio.key)
        .putString(KEY_RESULT_STYLE, s.resultStyle.key)
        .putString(KEY_RESULT_HEIGHT, s.resultHeight.key)
        .putString(KEY_BTN_STYLE, s.buttonStyle.key)
        .putString(KEY_BTN_POS, s.buttonPosition.key)
        .putString(KEY_BTN_LAYOUT, s.buttonLayout.key)
        .putString(KEY_BTN_HEIGHT, s.buttonHeight.key)
        .putFloat(KEY_UI_SCALE, s.uiScale.coerceIn(0.85f, 1.15f))
        .putString(KEY_SPACING, s.spacingDensity.key)
        .putString(KEY_LAUNCH_ANIM, s.launchAnimStyle.key)
        .putString(KEY_ICON_STYLE, s.appIconStyle.key)
        .apply()
}

fun loadTokens(ctx: Context): List<Token> {
    val raw = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(KEY_HISTORY, "") ?: ""
    if (raw.isBlank()) return emptyList()
    return raw.split(",").mapNotNull {
        when (it.trim().uppercase()) {
            "L" -> Token.L
            "H" -> Token.H
            else -> null
        }
    }
}

fun saveTokens(ctx: Context, tokens: List<Token>) {
    ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        .putString(KEY_HISTORY, tokens.joinToString(",") { it.name })
        .apply()
}
