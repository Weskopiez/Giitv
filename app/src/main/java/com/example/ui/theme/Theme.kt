package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

object TvDimens {
    val ShellInset = 16.dp
    val ShellRadius = 26.dp
    val SidebarWidth = 232.dp
    val HeroHeight = 224.dp
    val HeroHeightCompact = 248.dp
    val PosterWidth = 128.dp
    val PosterHeight = 192.dp
    val PosterWidthGrid = 136.dp
    val PosterHeightGrid = 204.dp
    val CardRadius = 16.dp
    val PillRadius = 24.dp
    val FocusBorderWidth = 3.dp
}

private val GiiDarkColorScheme = darkColorScheme(
    primary = GiiPeriwinkle,
    onPrimary = GiiVoid,
    primaryContainer = GiiPeriwinkleDeep,
    onPrimaryContainer = GiiTextPrimary,
    secondary = GiiViolet,
    onSecondary = GiiVoid,
    secondaryContainer = GiiPillSurface,
    onSecondaryContainer = GiiTextPrimary,
    tertiary = GiiCoral,
    onTertiary = GiiVoid,
    background = GiiVoid,
    onBackground = GiiTextPrimary,
    surface = GiiInkSolid,
    onSurface = GiiTextPrimary,
    surfaceVariant = GiiCardSurface,
    onSurfaceVariant = GiiTextSecondary,
    surfaceContainerLowest = GiiVoid,
    surfaceContainerLow = GiiInkSolid,
    surfaceContainer = GiiCardSurface,
    surfaceContainerHigh = GiiCardElevated,
    surfaceContainerHighest = GiiPillSurface,
    outline = GiiStrokeStrong,
    outlineVariant = GiiStrokeSubtle,
    error = GiiHeart,
    onError = GiiVoid
)

private val GiiShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun GiiTvTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GiiDarkColorScheme,
        typography = GiiTypography,
        shapes = GiiShapes,
        content = content
    )
}
