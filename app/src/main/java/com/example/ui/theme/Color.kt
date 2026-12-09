package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.data.BoardTheme

@Immutable
data class TileStyle(
    val background: Color,
    val content: Color,
)

@Immutable
data class PuzzlePalette(
    val bg: Color,
    val surface: Color,
    val border: Color,
    val board: Color,
    val cell: Color,
    val text: Color,
    val muted: Color,
    val primary: Color,
    val primaryText: Color,
    val overlay: Color,
    val gold: Color,
    val accentPeach: Color,
    val accentPeachText: Color,
    val accentGreen: Color,
    val accentGreenText: Color,
    val accentLavender: Color,
    val accentLavenderText: Color,
    val accentGold: Color,
    val accentGoldText: Color,
    val danger: Color,
)

val LightPuzzlePalette = PuzzlePalette(
    bg = Color(0xFFF7F3EA),
    surface = Color(0xFFFFFCF5),
    border = Color(0xFFE8E1D2),
    board = Color(0xFFE3DBC9),
    cell = Color(0xFFD8CFBA),
    text = Color(0xFF2A2620),
    muted = Color(0xFF6B604F),
    primary = Color(0xFF2E2A24),
    primaryText = Color(0xFFFBF8F1),
    overlay = Color(0xE0F7F3EA),
    gold = Color(0xFF8A6400),
    accentPeach = Color(0xFFF9C9A4),
    accentPeachText = Color(0xFF5A3417),
    accentGreen = Color(0xFFA8DDA0),
    accentGreenText = Color(0xFF17381A),
    accentLavender = Color(0xFFC9B8F0),
    accentLavenderText = Color(0xFF2E2152),
    accentGold = Color(0xFFF3D36B),
    accentGoldText = Color(0xFF4A3A00),
    danger = Color(0xFFA32B2B),
)

val GlassyPuzzlePalette = PuzzlePalette(
    bg = Color(0xFF0C162C),
    surface = Color(0x2BFFFFFF),
    border = Color(0x52FFFFFF),
    board = Color(0x24FFFFFF),
    cell = Color(0x1CFFFFFF),
    text = Color(0xFFF8FAFC),
    muted = Color(0xFFC8D9F0),
    primary = Color(0xEBFFFFFF),
    primaryText = Color(0xFF0E1B36),
    overlay = Color(0xD40C162D),
    gold = Color(0xFFFFE082),
    accentPeach = Color(0x47FFAD85),
    accentPeachText = Color(0xFFFFE4D6),
    accentGreen = Color(0x455EEAD4),
    accentGreenText = Color(0xFFD5FFF6),
    accentLavender = Color(0x47A78BFA),
    accentLavenderText = Color(0xFFF0EBFF),
    accentGold = Color(0x52FCD34D),
    accentGoldText = Color(0xFFFFF8D6),
    danger = Color(0xFFFF8E8E),
)

object BoardThemeColors {
    fun boardBackground(theme: BoardTheme): Color = when (theme) {
        BoardTheme.AURORA -> Color(0xFF1E2238)
        BoardTheme.GLASSY -> Color(0x26FFFFFF)
        BoardTheme.CREAM -> Color(0xFFE3DBC9)
        BoardTheme.BLUSH -> Color(0xFFF3DDE3)
        BoardTheme.MINT -> Color(0xFFD5EBE0)
        BoardTheme.NIGHT -> Color(0xFF2C2934)
    }

    fun emptyCellBackground(theme: BoardTheme): Color = when (theme) {
        BoardTheme.AURORA -> Color(0xFF2B3150)
        BoardTheme.GLASSY -> Color(0x18FFFFFF)
        BoardTheme.CREAM -> Color(0xFFD8CFBA)
        BoardTheme.BLUSH -> Color(0xFFE8CBD3)
        BoardTheme.MINT -> Color(0xFFC3E0D1)
        BoardTheme.NIGHT -> Color(0xFF3B3745)
    }

    fun previewDots(theme: BoardTheme): List<Color> = when (theme) {
        BoardTheme.AURORA -> listOf(
            Color(0xFF8CE7C8),
            Color(0xFF7AC8F5),
            Color(0xFFA78DF5),
            Color(0xFFFFE066),
        )
        BoardTheme.GLASSY -> listOf(
            Color(0x52E0F2FE),
            Color(0x5C7DD3FC),
            Color(0x66A78BFA),
            Color(0x88FDE047),
        )
        BoardTheme.CREAM -> listOf(
            Color(0xFFFBF1DC),
            Color(0xFFF9C9A4),
            Color(0xFFF6B49A),
            Color(0xFFF2A2A2),
        )
        BoardTheme.BLUSH -> listOf(
            Color(0xFFFCE4EC),
            Color(0xFFF8BBD0),
            Color(0xFFF48FB1),
            Color(0xFFCE93D8),
        )
        BoardTheme.MINT -> listOf(
            Color(0xFFE0F5EC),
            Color(0xFFB7E4C7),
            Color(0xFF95D5B2),
            Color(0xFF74C69D),
        )
        BoardTheme.NIGHT -> listOf(
            Color(0xFF3B3745),
            Color(0xFF4B4660),
            Color(0xFF7C6FD6),
            Color(0xFFB9A7F5),
        )
    }

    fun tileStyle(value: Int, theme: BoardTheme): TileStyle = when (theme) {
        BoardTheme.AURORA -> auroraTileStyle(value)
        BoardTheme.GLASSY -> glassyTileStyle(value)
        BoardTheme.CREAM -> creamTileStyle(value)
        BoardTheme.BLUSH -> blushTileStyle(value)
        BoardTheme.MINT -> mintTileStyle(value)
        BoardTheme.NIGHT -> nightTileStyle(value)
    }

    private fun glassyTileStyle(value: Int): TileStyle = when (value) {
        2 -> TileStyle(Color(0x3DFFFFFF), Color(0xFFF8FAFC))
        4 -> TileStyle(Color(0x4D93C5FD), Color(0xFFF0F9FF))
        8 -> TileStyle(Color(0x5C38BDF8), Color(0xFFFFFFFF))
        16 -> TileStyle(Color(0x612DD4BF), Color(0xFFFFFFFF))
        32 -> TileStyle(Color(0x66818CF8), Color(0xFFFFFFFF))
        64 -> TileStyle(Color(0x6EA855F7), Color(0xFFFFFFFF))
        128 -> TileStyle(Color(0x73EC4899), Color(0xFFFFFFFF))
        256 -> TileStyle(Color(0x78FB7185), Color(0xFFFFFFFF))
        512 -> TileStyle(Color(0x7DF59E0B), Color(0xFFFFFFFF))
        1024 -> TileStyle(Color(0x88FBBF24), Color(0xFF1F1600))
        2048 -> TileStyle(Color(0xA6FDE047), Color(0xFF1F1600))
        else -> TileStyle(Color(0x991E293B), Color(0xFFF8FAFC))
    }

    private fun auroraTileStyle(value: Int): TileStyle = when (value) {
        2 -> TileStyle(Color(0xFFE8F8F5), Color(0xFF143A36))
        4 -> TileStyle(Color(0xFFC7F2E3), Color(0xFF123D34))
        8 -> TileStyle(Color(0xFF8CE7C8), Color(0xFF0E332B))
        16 -> TileStyle(Color(0xFF7AC8F5), Color(0xFF0F2D4A))
        32 -> TileStyle(Color(0xFF8DA9F7), Color(0xFF172554))
        64 -> TileStyle(Color(0xFFA78DF5), Color(0xFF261754))
        128 -> TileStyle(Color(0xFFC482EC), Color(0xFF36124D))
        256 -> TileStyle(Color(0xFFEB89C0), Color(0xFF471232))
        512 -> TileStyle(Color(0xFFF79D84), Color(0xFF4F1E10))
        1024 -> TileStyle(Color(0xFFF9C966), Color(0xFF453000))
        2048 -> TileStyle(Color(0xFFFFE066), Color(0xFF3D2B00))
        else -> TileStyle(Color(0xFF101324), Color(0xFFEFF8FF))
    }

    private fun creamTileStyle(value: Int): TileStyle = when (value) {
        2 -> TileStyle(Color(0xFFFBF1DC), Color(0xFF5B4B33))
        4 -> TileStyle(Color(0xFFF6E3BD), Color(0xFF5B4B33))
        8 -> TileStyle(Color(0xFFF9C9A4), Color(0xFF5A3417))
        16 -> TileStyle(Color(0xFFF6B49A), Color(0xFF5A2A17))
        32 -> TileStyle(Color(0xFFF2A2A2), Color(0xFF5A1E1E))
        64 -> TileStyle(Color(0xFFE98F9C), Color(0xFF4D1220))
        128 -> TileStyle(Color(0xFFC9B8F0), Color(0xFF2E2152))
        256 -> TileStyle(Color(0xFFA9C3F2), Color(0xFF172B52))
        512 -> TileStyle(Color(0xFF9ED8D0), Color(0xFF0F3A35))
        1024 -> TileStyle(Color(0xFFA8DDA0), Color(0xFF17381A))
        2048 -> TileStyle(Color(0xFFF3D36B), Color(0xFF4A3A00))
        else -> TileStyle(Color(0xFF3C3A32), Color(0xFFFBF8F1))
    }

    private fun blushTileStyle(value: Int): TileStyle = when (value) {
        2 -> TileStyle(Color(0xFFFCE4EC), Color(0xFF5A2A3B))
        4 -> TileStyle(Color(0xFFF8BBD0), Color(0xFF5A2236))
        8 -> TileStyle(Color(0xFFF48FB1), Color(0xFF4D142A))
        16 -> TileStyle(Color(0xFFF6B49A), Color(0xFF5A2A17))
        32 -> TileStyle(Color(0xFFCE93D8), Color(0xFF3E184A))
        64 -> TileStyle(Color(0xFFB39DDB), Color(0xFF2B1C54))
        128 -> TileStyle(Color(0xFFC9B8F0), Color(0xFF2E2152))
        256 -> TileStyle(Color(0xFFA9C3F2), Color(0xFF172B52))
        512 -> TileStyle(Color(0xFF9ED8D0), Color(0xFF0F3A35))
        1024 -> TileStyle(Color(0xFFA8DDA0), Color(0xFF17381A))
        2048 -> TileStyle(Color(0xFFF3D36B), Color(0xFF4A3A00))
        else -> TileStyle(Color(0xFF4A2535), Color(0xFFFFF5F8))
    }

    private fun mintTileStyle(value: Int): TileStyle = when (value) {
        2 -> TileStyle(Color(0xFFE0F5EC), Color(0xFF1D4533))
        4 -> TileStyle(Color(0xFFB7E4C7), Color(0xFF163D2B))
        8 -> TileStyle(Color(0xFF95D5B2), Color(0xFF103524))
        16 -> TileStyle(Color(0xFF74C69D), Color(0xFF0B2C1D))
        32 -> TileStyle(Color(0xFF9ED8D0), Color(0xFF0F3A35))
        64 -> TileStyle(Color(0xFF8ECAE6), Color(0xFF0C3042))
        128 -> TileStyle(Color(0xFFA9C3F2), Color(0xFF172B52))
        256 -> TileStyle(Color(0xFFC9B8F0), Color(0xFF2E2152))
        512 -> TileStyle(Color(0xFFF9C9A4), Color(0xFF5A3417))
        1024 -> TileStyle(Color(0xFFA8DDA0), Color(0xFF17381A))
        2048 -> TileStyle(Color(0xFFF3D36B), Color(0xFF4A3A00))
        else -> TileStyle(Color(0xFF1B3A2C), Color(0xFFEFFAF4))
    }

    private fun nightTileStyle(value: Int): TileStyle = when (value) {
        2 -> TileStyle(Color(0xFF4B4660), Color(0xFFF3EEE3))
        4 -> TileStyle(Color(0xFF5D5678), Color(0xFFF3EEE3))
        8 -> TileStyle(Color(0xFF7C6FD6), Color(0xFFFFFFFF))
        16 -> TileStyle(Color(0xFF9484E8), Color(0xFFFFFFFF))
        32 -> TileStyle(Color(0xFFB9A7F5), Color(0xFF1E1936))
        64 -> TileStyle(Color(0xFFD4A5F5), Color(0xFF2D1640))
        128 -> TileStyle(Color(0xFFF299B8), Color(0xFF3E1324))
        256 -> TileStyle(Color(0xFF82B6F2), Color(0xFF122742))
        512 -> TileStyle(Color(0xFF7AD7C9), Color(0xFF0D332E))
        1024 -> TileStyle(Color(0xFFA8DDA0), Color(0xFF17381A))
        2048 -> TileStyle(Color(0xFFF3D36B), Color(0xFF4A3A00))
        else -> TileStyle(Color(0xFFFBF8F1), Color(0xFF17161C))
    }
}
