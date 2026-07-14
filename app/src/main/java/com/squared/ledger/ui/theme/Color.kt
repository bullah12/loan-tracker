package com.squared.ledger.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Squared design tokens (dark, fixed). Hex values are the sRGB conversions of
 * the OKLCH values in the design handoff. The app renders a single considered
 * dark theme, so there is no light palette here.
 */

// -- Surfaces --------------------------------------------------------------
/** App background — oklch(15% 0.006 160). */
val SquaredBackground = Color(0xFF0E1210)

/** Primary card surface — oklch(20% 0.01 160). */
val SquaredCardSurface = Color(0xFF191E1B)

/** Nested / list-row surface (card surface at ~60% over the background). */
val SquaredNestedSurface = Color(0x99191E1B)

/** Small icon-swatch / control background — oklch(21–27% 0.01 160). */
val SquaredSwatch = Color(0xFF2B322E)

/** Hairline card border — oklch(32% 0.01 160) drawn at 50% alpha. */
val SquaredCardBorder = Color(0xFF3A423E)

// -- Text ------------------------------------------------------------------
val SquaredTextPrimary = Color(0xFFF5F6F4)   // oklch(97% 0.004 160)
val SquaredTextSecondary = Color(0xFF9CA39E) // oklch(65% 0.01 160)
val SquaredTextMuted = Color(0xFF7C837E)     // oklch(57% 0.01 160)

// -- Semantic --------------------------------------------------------------
/** Accent: owed-to-you / positive / active nav. */
val SquaredAccent = Color(0xFF3DDC97)

/** Text/icon color to sit on top of the accent fill. */
val SquaredOnAccent = Color(0xFF0B1410)

/** Negative: you-owe / destructive — oklch(72% 0.15 25). */
val SquaredNegative = Color(0xFFE8735C)

/** Translucent accent wash used behind the "Owes you" status pill. */
val SquaredAccentWash = Color(0x263DDC97)

/** Translucent negative wash used behind the "You owe" status pill. */
val SquaredNegativeWash = Color(0x26E8735C)

// -- Avatar palette --------------------------------------------------------
// Index stored on the contact (LedgerRepository.AVATAR_PALETTE_SIZE = 8), all
// roughly oklch(68% 0.13 <hue>): light, mid-chroma fills that carry dark text.
val AvatarColors = listOf(
    Color(0xFFB98FE0), // purple  (hue 300)
    Color(0xFF8FAEE8), // blue    (hue 250)
    Color(0xFFCBA968), // amber   (hue 75)
    Color(0xFFE091A6), // pink    (hue 0)
    Color(0xFF7CC7B0), // teal    (hue 175)
    Color(0xFFE0A17C), // coral   (hue 45)
    Color(0xFF9B9BE0), // indigo  (hue 285)
    Color(0xFF7EC0D8), // sky     (hue 220)
)

/** Text color drawn on top of an avatar fill (near-black, per the design). */
val AvatarOnColor = Color(0xFF0E1210)
