package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ArcadeArenaColorScheme = darkColorScheme(
    primary = ArenaGold,
    onPrimary = Color(0xFF1F1600),
    primaryContainer = ArenaCardSurfaceLight,
    onPrimaryContainer = ArenaInkWhite,
    secondary = LudoBlue,
    onSecondary = Color(0xFF001C33),
    background = ArenaNavyDeep,
    onBackground = ArenaInkWhite,
    surface = ArenaCardSurface,
    onSurface = ArenaInkWhite,
    surfaceVariant = ArenaCardSurfaceLight,
    onSurfaceVariant = ArenaMutedInk,
    outline = ArenaOutline,
)

@Composable
fun LudoTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = ArcadeArenaColorScheme,
        typography = LudoTypography,
        content = content,
    )
}
