package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.BoardTheme

val LocalPuzzlePalette = staticCompositionLocalOf { LightPuzzlePalette }
val LocalIsGlassyTheme = staticCompositionLocalOf { false }

private val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun Puzzle2048Theme(
    boardTheme: BoardTheme = BoardTheme.CREAM,
    content: @Composable () -> Unit,
) {
    val isGlassy = boardTheme == BoardTheme.GLASSY
    val palette = if (isGlassy) GlassyPuzzlePalette else LightPuzzlePalette

    val colorScheme = if (isGlassy) {
        darkColorScheme(
            primary = palette.primary,
            onPrimary = palette.primaryText,
            background = palette.bg,
            onBackground = palette.text,
            surface = Color(0xEB15223D),
            onSurface = palette.text,
            surfaceVariant = palette.board,
            onSurfaceVariant = palette.muted,
            outline = palette.border,
            error = palette.danger,
        )
    } else {
        lightColorScheme(
            primary = palette.primary,
            onPrimary = palette.primaryText,
            background = palette.bg,
            onBackground = palette.text,
            surface = palette.surface,
            onSurface = palette.text,
            surfaceVariant = palette.board,
            onSurfaceVariant = palette.muted,
            outline = palette.border,
            error = palette.danger,
        )
    }

    CompositionLocalProvider(
        LocalPuzzlePalette provides palette,
        LocalIsGlassyTheme provides isGlassy,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content,
        )
    }
}

@Composable
fun GlassyBackdrop(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF091224),
                        Color(0xFF10213E),
                        Color(0xFF1B1945),
                        Color(0xFF0A1930),
                    ),
                ),
            ),
    ) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x6638BDF8),
                    Color(0x1838BDF8),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.14f, size.height * 0.16f),
                radius = size.maxDimension * 0.48f,
            ),
            radius = size.maxDimension * 0.48f,
            center = Offset(size.width * 0.14f, size.height * 0.16f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x668B5CF6),
                    Color(0x188B5CF6),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.88f, size.height * 0.44f),
                radius = size.maxDimension * 0.52f,
            ),
            radius = size.maxDimension * 0.52f,
            center = Offset(size.width * 0.88f, size.height * 0.44f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x522DD4BF),
                    Color(0x142DD4BF),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.28f, size.height * 0.86f),
                radius = size.maxDimension * 0.46f,
            ),
            radius = size.maxDimension * 0.46f,
            center = Offset(size.width * 0.28f, size.height * 0.86f),
        )
    }
}

object PuzzleTheme {
    val palette: PuzzlePalette
        @Composable
        @ReadOnlyComposable
        get() = LocalPuzzlePalette.current

    val isGlassy: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalIsGlassyTheme.current

    @Composable
    fun cardBorder(
        width: Dp = 1.dp,
        fallbackColor: Color = palette.border,
    ): BorderStroke = if (isGlassy) {
        BorderStroke(
            width = width,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0x8CFFFFFF),
                    Color(0x28FFFFFF),
                    Color(0x54FFFFFF),
                ),
            ),
        )
    } else {
        BorderStroke(width, fallbackColor)
    }

    @Composable
    @ReadOnlyComposable
    fun dialogSurfaceColor(): Color = if (isGlassy) {
        Color(0xEB15223D)
    } else {
        palette.surface
    }
}
