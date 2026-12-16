package ui

// B-14 夜间模式：亮/暗两套色板，颜色用 0xAARRGGBB 的 Long 表示
class Theme(
    val dark: Boolean,
    val background: Long,
    val surface: Long,
    val text: Long,
    val subText: Long,
    val accent: Long,
    val danger: Long
)

fun lightTheme(): Theme = Theme(false, 0xFFFFFFFFL, 0xFFF5F5F5L, 0xFF1A1A1AL, 0xFF6B6B6BL, 0xFF2F6BFFL, 0xFFD93B3BL)

fun darkTheme(): Theme = Theme(true, 0xFF121212L, 0xFF1E1E1EL, 0xFFEDEDEDL, 0xFF9A9A9AL, 0xFF6FA8FFL, 0xFFFF6B6BL)
