package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalPuzzlePalette = staticCompositionLocalOf { LightPuzzlePalette }

private val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun Puzzle2048Theme(
    content: @Composable () -> Unit,
) {
    val palette = LightPuzzlePalette

    val colorScheme = lightColorScheme(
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

    CompositionLocalProvider(LocalPuzzlePalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content,
        )
    }
}

object PuzzleTheme {
    val palette: PuzzlePalette
        @Composable
        @ReadOnlyComposable
        get() = LocalPuzzlePalette.current
}
