package village.xuhh.`fun`.ui.theme

import androidx.compose.ui.graphics.Color

object GlassColors {
    // ===== 暗色模式（整体提亮、降低暗沉，保留清透绿意） =====
    object Dark {
        val gradientStart = Color(0xFF182C20)
        val gradientMid = Color(0xFF243D2E)
        val gradientEnd = Color(0xFF304F3A)

        val glassBackground = Color(0x28FFFFFF)
        val glassBorder = Color(0x42FFFFFF)

        val textPrimary = Color.White
        val textSecondary = Color(0xC0FFFFFF)
        val textHint = Color(0x99FFFFFF)

        val accent = Color(0xFF76F2B8)
        val accentSecondary = Color(0xFFC1F8D2)
        val accentWarm = Color(0xFFFF7C7C)
        val accentGold = Color(0xFFFFE055)

        val surface = Color.Transparent
        val onSurface = Color.White
    }

    // ===== 亮色模式（大幅提亮、更清新浅田园风，降低浓绿） =====
    object Light {
        val gradientStart = Color(0xFFF7FBF0)
        val gradientMid = Color(0xFFE8F4D9)
        val gradientEnd = Color(0xFFD8ECC2)

        val glassBackground = Color(0x66FFFFFF)
        val glassBorder = Color(0x4DFFFFFF)

        val textPrimary = Color(0xFF244224)
        val textSecondary = Color(0xFF587858)
        val textHint = Color(0xFF88A888)

        val accent = Color(0xFF72C476)
        val accentSecondary = Color(0xFF8FCE93)
        val accentWarm = Color(0xFFE53935)
        val accentGold = Color(0xFFFFB726)

        val surface = Color.Transparent
        val onSurface = Color(0xFF244224)
    }

    // 通用功能色（同步提亮，视觉更柔和）
    val success = Color(0xFF76F2B8)
    val warning = Color(0xFFFFE055)
    val error = Color(0xFFFF7C7C)
    val info = Color(0xFF76F2B8)
}