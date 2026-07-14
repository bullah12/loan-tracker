package com.squared.ledger.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * Type scale mapped to the design handoff (Inter). Inter isn't bundled, so we
 * ride the platform sans-serif with the specified sizes and weights — the
 * proportions and hierarchy are what carry the look.
 */
val SquaredTypography = Typography(
    // Screen titles: "Squared" / "Activity" / "Settings" — 26sp / 800.
    headlineSmall = TextStyle(
        fontSize = 26.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.01).em,
    ),
    // Large signed amounts on Transaction Detail — 36sp / 800.
    headlineMedium = TextStyle(
        fontSize = 34.sp,
        lineHeight = 38.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.02).em,
    ),
    // Net-balance headline on Home — 30sp / 800.
    displaySmall = TextStyle(
        fontSize = 30.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.02).em,
    ),
    // Card headline / person name — 16sp / 700.
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Bold,
    ),
    // Secondary amount (owed / you owe columns) — 20sp / 700.
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Bold,
    ),
    // List-item primary text — 15sp / 600.
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    // Body / values — 14sp / 500.
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 19.sp,
        fontWeight = FontWeight.Medium,
    ),
    // Row subtitles — 13sp / 500.
    bodySmall = TextStyle(
        fontSize = 13.sp,
        lineHeight = 17.sp,
        fontWeight = FontWeight.Medium,
    ),
    // Chip / button labels — 13sp / 600.
    labelLarge = TextStyle(
        fontSize = 13.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    // Nav labels — 12sp / 600.
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    // Eyebrow / direction labels — 12sp / 500.
    labelSmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium,
    ),
)
