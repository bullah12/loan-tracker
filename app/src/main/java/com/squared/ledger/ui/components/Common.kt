package com.squared.ledger.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.squared.ledger.ui.theme.AvatarColors
import com.squared.ledger.ui.theme.LocalBalanceColors
import com.squared.ledger.util.Format

@Composable
fun ContactAvatar(name: String, colorIndex: Int, size: Dp = 44.dp) {
    val color = AvatarColors[colorIndex % AvatarColors.size]
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = name.trim().take(1).uppercase().ifEmpty { "?" },
            color = Color.White,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

/**
 * Renders a net balance in the semantic color: green when they owe me
 * (positive), red when I owe them (negative), muted when settled.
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
        fontWeight = FontWeight.SemiBold,
        style = style,
        textAlign = TextAlign.End,
        modifier = modifier,
    )
}
