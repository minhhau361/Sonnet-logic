package com.sonnetlogic.app.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class ThemeId(val key: String) {
    ATELIER("atelier"),
    CODEX("codex"),
    CLAUDE("claude"),
    LITE("lite"),
    ARCTIC("arctic"),
    TOKYO("tokyo"),
    NORD("nord"),
    FOREST("forest"),
    AMBER("amber"),
    DRACULA("dracula"),
    OCEAN("ocean"),
    ROSEWOOD("rosewood"),
    PAPER("paper"),
    CYBER("cyber");

    companion object {
        fun fromKey(key: String?): ThemeId = entries.firstOrNull { it.key == key } ?: ATELIER
    }
}

enum class BoardSize(val key: String, val label: String, val cellDp: Dp) {
    AUTO("auto", "Tự động", 30.dp),
    COMPACT("compact", "Gọn", 24.dp),
    REGULAR("regular", "Chuẩn", 32.dp),
    LARGE("large", "Lớn", 40.dp);

    companion object {
        fun fromKey(key: String?): BoardSize = entries.firstOrNull { it.key == key } ?: AUTO
    }
}

enum class BoardStyle(val key: String, val label: String) {
    CLASSIC("classic", "Cổ điển"),
    FILLED("filled", "Đặc màu"),
    MINIMAL("minimal", "Tối giản"),
    BORDERED("bordered", "Viền rõ");

    companion object {
        fun fromKey(key: String?): BoardStyle = entries.firstOrNull { it.key == key } ?: CLASSIC
    }
}

enum class BoardRatio(val key: String, val label: String, val dragonWeight: Float, val beadWeight: Float) {
    BALANCED("balanced", "Cân bằng", 1f, 1f),
    DRAGON("dragon", "Ưu tiên Rồng", 1.65f, 0.85f),
    BEAD("bead", "Ưu tiên Hạt", 0.85f, 1.65f);

    companion object {
        fun fromKey(key: String?): BoardRatio = entries.firstOrNull { it.key == key } ?: BALANCED
    }
}

enum class ResultStyle(val key: String, val label: String) {
    HERO("hero", "Hero"),
    SPOTLIGHT("spotlight", "Spotlight"),
    DASHBOARD("dashboard", "Dashboard"),
    RING("ring", "Vòng tròn"),
    EDITORIAL("editorial", "Tối giản"),
    CARDS("cards", "Hai thẻ"),
    SPLIT("split", "Thanh đôi"),
    COMPACT("compact", "Thu gọn");

    companion object {
        fun fromKey(key: String?): ResultStyle = entries.firstOrNull { it.key == key } ?: HERO
    }
}

enum class ThinkingAnimStyle(val key: String, val label: String) {
    SCANNER("scanner", "Quét tia"),
    PULSE("pulse", "Sóng radar"),
    MATRIX("matrix", "Sóng cột"),
    ORBIT("orbit", "Quỹ đạo L/H"),
    TYPEWRITER("typewriter", "Terminal"),
    SHIMMER("shimmer", "Ánh quét");

    companion object {
        fun fromKey(key: String?): ThinkingAnimStyle =
            entries.firstOrNull { it.key == key } ?: SCANNER
    }
}

enum class ResultHeight(val key: String, val label: String) {
    COMPACT("compact", "Gọn"),
    NORMAL("normal", "Chuẩn"),
    TALL("tall", "Cao");

    companion object {
        fun fromKey(key: String?): ResultHeight = entries.firstOrNull { it.key == key } ?: NORMAL
    }
}

enum class ButtonStyle(val key: String, val label: String) {
    THREED("3d", "Nổi 3D"),
    FLAT("flat", "Phẳng"),
    OUTLINE("outline", "Viền nét"),
    PILL("pill", "Bo tròn");

    companion object {
        fun fromKey(key: String?): ButtonStyle = entries.firstOrNull { it.key == key } ?: THREED
    }
}

enum class ButtonPosition(val key: String, val label: String) {
    BOTTOM("bottom", "Dưới cùng"),
    TOP("top", "Phía trên");

    companion object {
        fun fromKey(key: String?): ButtonPosition = entries.firstOrNull { it.key == key } ?: BOTTOM
    }
}

enum class ButtonLayout(val key: String, val label: String) {
    AUTO("auto", "Tự động"),
    PHONE("phone", "2 hàng dọc"),
    TABLET("tablet", "1 hàng ngang"),
    REVERSE("reverse", "Đảo H↔L");

    companion object {
        fun fromKey(key: String?): ButtonLayout = entries.firstOrNull { it.key == key } ?: AUTO
    }
}

enum class ButtonHeight(val key: String, val label: String, val primaryDp: Dp, val secondaryDp: Dp, val tabletDp: Dp) {
    COMPACT("compact", "Gọn", 48.dp, 40.dp, 50.dp),
    NORMAL("normal", "Chuẩn", 58.dp, 46.dp, 62.dp),
    TALL("tall", "Lớn", 68.dp, 54.dp, 72.dp);

    companion object {
        fun fromKey(key: String?): ButtonHeight = entries.firstOrNull { it.key == key } ?: NORMAL
    }
}

enum class AnimationStyle(val key: String, val label: String) {
    SPRING("spring", "Đàn hồi"),
    SMOOTH("smooth", "Mượt"),
    ZOOM("zoom", "Thu phóng"),
    INSTANT("instant", "Tức thì");

    companion object {
        fun fromKey(key: String?): AnimationStyle = entries.firstOrNull { it.key == key } ?: SPRING
    }
}

enum class LaunchAnimStyle(val key: String, val label: String) {
    RING("ring", "Vòng cầu"),
    PULSE("pulse", "Nhịp icon"),
    CURTAIN("curtain", "Rèm mở"),
    NONE("none", "Tắt");

    companion object {
        fun fromKey(key: String?): LaunchAnimStyle = entries.firstOrNull { it.key == key } ?: RING
    }
}

enum class SpacingDensity(val key: String, val label: String, val gapDp: Dp, val padDp: Dp) {
    TIGHT("tight", "Khít", 5.dp, 8.dp),
    NORMAL("normal", "Chuẩn", 8.dp, 12.dp),
    SPACIOUS("spacious", "Thoáng", 11.dp, 15.dp);

    companion object {
        fun fromKey(key: String?): SpacingDensity = entries.firstOrNull { it.key == key } ?: NORMAL
    }
}

enum class AppIconStyle(
    val key: String,
    val label: String,
    val aliasName: String,
    val bg: Color,
    val ring: Color,
    val dot: Color,
    val accent: Color
) {
    OBSIDIAN(
        "obsidian",
        "Obsidian",
        ".IconObsidian",
        Color(0xFF0B0E14),
        Color(0xFF10B981),
        Color(0xFFF43F5E),
        Color(0xFFF59E0B)
    ),
    EMERALD(
        "emerald",
        "Ngọc lục",
        ".IconEmerald",
        Color(0xFF062018),
        Color(0xFF34D399),
        Color(0xFFFBBF24),
        Color(0xFF10B981)
    ),
    CRIMSON(
        "crimson",
        "Hồng ngọc",
        ".IconCrimson",
        Color(0xFF230B12),
        Color(0xFFFB7185),
        Color(0xFF38BDF8),
        Color(0xFFF43F5E)
    ),
    MONO(
        "mono",
        "Tối giản Mono",
        ".IconMono",
        Color(0xFF16181D),
        Color(0xFFF1F5F9),
        Color(0xFF94A3B8),
        Color(0xFFCBD5E1)
    );

    companion object {
        fun fromKey(key: String?): AppIconStyle = entries.firstOrNull { it.key == key } ?: OBSIDIAN
    }
}

data class AppSettings(
    val themeId: ThemeId = ThemeId.ATELIER,
    val animations: Boolean = true,
    val animationStyle: AnimationStyle = AnimationStyle.SPRING,
    val thinkingAnimStyle: ThinkingAnimStyle = ThinkingAnimStyle.SCANNER,
    val showBeadIndex: Boolean = true,
    val showBigRoad: Boolean = true,
    val showBeadPlate: Boolean = true,
    val simulateThinking: Boolean = false,
    val boardSize: BoardSize = BoardSize.AUTO,
    val boardStyle: BoardStyle = BoardStyle.CLASSIC,
    val boardRatio: BoardRatio = BoardRatio.BALANCED,
    val resultStyle: ResultStyle = ResultStyle.HERO,
    val resultHeight: ResultHeight = ResultHeight.NORMAL,
    val buttonStyle: ButtonStyle = ButtonStyle.THREED,
    val buttonPosition: ButtonPosition = ButtonPosition.BOTTOM,
    val buttonLayout: ButtonLayout = ButtonLayout.AUTO,
    val buttonHeight: ButtonHeight = ButtonHeight.NORMAL,
    val uiScale: Float = 1f,
    val spacingDensity: SpacingDensity = SpacingDensity.NORMAL,
    val launchAnimStyle: LaunchAnimStyle = LaunchAnimStyle.RING,
    val appIconStyle: AppIconStyle = AppIconStyle.OBSIDIAN
)
