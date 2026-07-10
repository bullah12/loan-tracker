package com.squared.ledger.ui.theme

import androidx.compose.ui.graphics.Color

// Balance colors: green = owed to me, red = I owe.
val PositiveGreen = Color(0xFF2E7D32)
val PositiveGreenDark = Color(0xFF81C784)
val NegativeRed = Color(0xFFC62828)
val NegativeRedDark = Color(0xFFE57373)

// Avatar palette — index stored on the contact (LedgerRepository.AVATAR_PALETTE_SIZE).
val AvatarColors = listOf(
    Color(0xFF6750A4),
    Color(0xFF00696D),
    Color(0xFF8B5000),
    Color(0xFF984061),
    Color(0xFF2E6C2A),
    Color(0xFF00639A),
    Color(0xFF7D5260),
    Color(0xFF5B5891),
)

val LightPrimary = Color(0xFF1B5E20)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFA5D6A7)
val LightBackground = Color(0xFFFBFDF7)
val LightSurface = Color(0xFFFBFDF7)
val LightSurfaceVariant = Color(0xFFE0E4DB)

val DarkPrimary = Color(0xFF81C784)
val DarkOnPrimary = Color(0xFF0A3910)
val DarkPrimaryContainer = Color(0xFF2E5231)
val DarkBackground = Color(0xFF111411)
val DarkSurface = Color(0xFF111411)
val DarkSurfaceVariant = Color(0xFF3F443D)
