package com.squared.ledger.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.squared.ledger.ui.theme.AvatarColors
import com.squared.ledger.ui.theme.AvatarOnColor
import com.squared.ledger.ui.theme.LocalBalanceColors
import com.squared.ledger.util.Format

/**
 * Initials avatar. Circular on people/detail; a rounded square in the Activity
 * feed. The fill is the contact's palette hue and the initial is drawn in
 * near-black to match the design's high-contrast chips.
 */
@Composable
fun ContactAvatar(
    name: String,
    colorIndex: Int,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    shape: Shape = CircleShape,
) {
    val color = AvatarColors[colorIndex % AvatarColors.size]
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(color),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = name.trim().take(1).uppercase().ifEmpty { "?" },
            color = AvatarOnColor,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.36f).sp,
        )
    }
}

/** Rounded-square avatar variant used by the Activity feed rows. */
@Composable
fun ContactAvatarSquare(name: String, colorIndex: Int, size: Dp = 38.dp) =
    ContactAvatar(name, colorIndex, size = size, shape = RoundedCornerShape(12.dp))

/**
 * Renders a net balance in the semantic color: accent when they owe me
 * (positive), coral when I owe them (negative), muted when settled.
 */
@Composable
fun BalanceText(
    balanceMinor: Long,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.titleMedium,
) {
    val colors = LocalBalanceColors.current
    val color = when {
        balanceMinor > 0 -> colors.positive
        balanceMinor < 0 -> colors.negative
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Text(
        text = Format.moneyAbs(balanceMinor),
        color = color,
        fontWeight = FontWeight.Bold,
        style = style,
        textAlign = TextAlign.End,
        modifier = modifier,
    )
}
