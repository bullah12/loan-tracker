package com.squared.ledger.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.squared.ledger.ui.theme.SquaredTheme

/** Uppercase, tracked section/eyebrow label — 12sp / 700. */
@Composable
fun Eyebrow(text: String, modifier: Modifier = Modifier, color: Color = SquaredTheme.colors.textMuted) {
    Text(
        text = text.uppercase(),
        modifier = modifier,
        color = color,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.06.em,
    )
}

/** A section header row: bold title on the left, muted trailing text on right. */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: String? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SquaredTheme.colors.textPrimary)
        if (trailing != null) {
            Text(trailing, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = SquaredTheme.colors.textMuted)
        }
    }
}

/** Rounded, bordered card surface — the workhorse container of the redesign. */
@Composable
fun SquaredCard(
    modifier: Modifier = Modifier,
    cornerRadius: androidx.compose.ui.unit.Dp = 24.dp,
    color: Color = SquaredTheme.colors.cardSurface,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = color,
        border = BorderStroke(1.dp, SquaredTheme.colors.cardBorder.copy(alpha = 0.5f)),
    ) {
        Box(Modifier.padding(contentPadding)) { content() }
    }
}

/** Translucent status pill ("Owes you" / "You owe") tinted per sign. */
@Composable
fun StatusPill(text: String, positive: Boolean) {
    val colors = SquaredTheme.colors
    val fg = if (positive) colors.accent else colors.negative
    val bg = if (positive) colors.accentWash else colors.negativeWash
    Text(
        text = text,
        color = fg,
        fontSize = 12.5.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(100.dp))
            .background(bg)
            .padding(horizontal = 14.dp, vertical = 6.dp),
    )
}

// ---- Bottom navigation ----------------------------------------------------

enum class SquaredTab(val label: String) { HOME("Home"), ACTIVITY("Activity"), SETTINGS("Settings") }

/**
 * Persistent 3-item bottom nav. Icons are drawn as simple geometry (square
 * outline / stacked bars / circle outline) so no vector assets are needed.
 */
@Composable
fun SquaredBottomBar(
    selected: SquaredTab,
    onSelect: (SquaredTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SquaredTheme.colors
    Surface(color = colors.background, modifier = modifier.fillMaxWidth()) {
        Column {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colors.cardBorder.copy(alpha = 0.5f))
            )
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 10.dp, bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                SquaredTab.entries.forEach { tab ->
                    val active = tab == selected
                    val tint = if (active) colors.accent else colors.textMuted
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .selectable(
                                selected = active,
                                role = Role.Tab,
                                onClick = { onSelect(tab) },
                            )
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        NavGlyph(tab = tab, tint = tint)
                        Text(
                            tab.label,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                            color = tint,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavGlyph(tab: SquaredTab, tint: Color) {
    androidx.compose.foundation.Canvas(modifier = Modifier.size(22.dp)) {
        val stroke = 2.dp.toPx()
        when (tab) {
            SquaredTab.HOME -> {
                val inset = stroke / 2
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - stroke, size.height - stroke),
                    cornerRadius = CornerRadius(6.dp.toPx()),
                    style = Stroke(width = stroke),
                )
            }
            SquaredTab.ACTIVITY -> {
                val barW = size.width * 0.9f
                val widths = listOf(barW, barW * 0.7f, barW * 0.85f)
                val gap = size.height * 0.30f
                val top = (size.height - gap * 2) / 2
                widths.forEachIndexed { i, w ->
                    val y = top + gap * i
                    drawRoundRect(
                        color = tint,
                        topLeft = Offset(0f, y - stroke / 2),
                        size = Size(w, stroke),
                        cornerRadius = CornerRadius(stroke),
                    )
                }
            }
            SquaredTab.SETTINGS -> {
                val inset = stroke / 2
                drawCircle(
                    color = tint,
                    radius = (size.minDimension - stroke) / 2,
                    center = Offset(size.width / 2, size.height / 2),
                    style = Stroke(width = stroke),
                )
                // subtle center dot keeps it from reading as an empty ring
                rotate(0f) {
                    drawCircle(color = tint, radius = stroke * 0.9f, center = center)
                }
            }
        }
    }
}
