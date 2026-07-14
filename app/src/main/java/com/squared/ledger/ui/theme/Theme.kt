package com.squared.ledger.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Semantic balance colors: green = owed to me, red/coral = I owe. */
data class BalanceColors(val positive: Color, val negative: Color)

val LocalBalanceColors = staticCompositionLocalOf {
    BalanceColors(SquaredAccent, SquaredNegative)
}

/**
 * Extended palette that Material's [androidx.compose.material3.ColorScheme]
 * has no slot for — card surfaces, hairline borders, and the muted text tier.
 * Pulled from the composition so screens read tokens instead of raw hex.
 */
data class SquaredColors(
    val background: Color = SquaredBackground,
    val cardSurface: Color = SquaredCardSurface,
    val nestedSurface: Color = SquaredNestedSurface,
    val swatch: Color = SquaredSwatch,
    val cardBorder: Color = SquaredCardBorder,
    val textPrimary: Color = SquaredTextPrimary,
    val textSecondary: Color = SquaredTextSecondary,
    val textMuted: Color = SquaredTextMuted,
    val accent: Color = SquaredAccent,
    val onAccent: Color = SquaredOnAccent,
    val negative: Color = SquaredNegative,
    val accentWash: Color = SquaredAccentWash,
    val negativeWash: Color = SquaredNegativeWash,
)

val LocalSquaredColors = staticCompositionLocalOf { SquaredColors() }

/** Convenience accessor: `SquaredTheme.colors.accent`. */
object SquaredTheme {
    val colors: SquaredColors
        @Composable get() = LocalSquaredColors.current
}

private val DarkColors = darkColorScheme(
    primary = SquaredAccent,
    onPrimary = SquaredOnAccent,
    primaryContainer = SquaredAccent,
    onPrimaryContainer = SquaredOnAccent,
    secondary = SquaredAccent,
    onSecondary = SquaredOnAccent,
    background = SquaredBackground,
    onBackground = SquaredTextPrimary,
    surface = SquaredCardSurface,
    onSurface = SquaredTextPrimary,
    surfaceVariant = SquaredSwatch,
    onSurfaceVariant = SquaredTextSecondary,
    outline = SquaredCardBorder,
    outlineVariant = SquaredCardBorder,
    error = SquaredNegative,
    onError = SquaredOnAccent,
)

/**
 * Single, fixed dark theme. Dynamic color and the system light/dark setting
 * are intentionally ignored — the handoff colors are final and pixel-accurate.
 */
@Composable
fun SquaredTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalBalanceColors provides BalanceColors(SquaredAccent, SquaredNegative),
        LocalSquaredColors provides SquaredColors(),
    ) {
        MaterialTheme(
            colorScheme = DarkColors,
            typography = SquaredTypography,
            content = content,
        )
    }
}
