package com.squared.ledger.ui.activity

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.squared.ledger.data.model.TransactionWithContact
import com.squared.ledger.ui.components.ContactAvatarSquare
import com.squared.ledger.ui.components.Eyebrow
import com.squared.ledger.ui.components.SquaredBottomBar
import com.squared.ledger.ui.components.SquaredCard
import com.squared.ledger.ui.components.SquaredTab
import com.squared.ledger.ui.theme.SquaredTheme
import com.squared.ledger.util.Format

/** Cross-contact activity feed: filter chips over date-grouped transaction rows. */
@Composable
fun ActivityScreen(
    onOpenTransaction: (txId: String) -> Unit,
    onSelectTab: (SquaredTab) -> Unit,
    viewModel: ActivityViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val colors = SquaredTheme.colors

    Scaffold(
        containerColor = colors.background,
        bottomBar = { SquaredBottomBar(selected = SquaredTab.ACTIVITY, onSelect = onSelectTab) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Text(
                "Activity",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.textPrimary,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 12.dp),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ActivityFilter.entries.forEach { filter ->
                    FilterChip(
                        label = filter.label,
                        selected = filter == state.filter,
                        onClick = { viewModel.setFilter(filter) },
                    )
                }
            }

            if (state.groups.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text("Nothing here yet", color = colors.textPrimary, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Entries you log will show up in this feed.",
                        color = colors.textMuted,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp),
                ) {
                    state.groups.forEach { group ->
                        item(key = group.key) {
                            Column {
                                Eyebrow(group.header, color = colors.textMuted)
                                Column(
                                    modifier = Modifier.padding(top = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    group.items.forEach { row ->
                                        ActivityRow(row = row, onClick = { onOpenTransaction(row.transaction.id) })
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = SquaredTheme.colors
    val bg = if (selected) colors.accent else androidx.compose.ui.graphics.Color.Transparent
    val fg = if (selected) colors.onAccent else colors.textSecondary
    Text(
        text = label,
        color = fg,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(RoundedCornerShape(100.dp))
            .then(
                if (selected) Modifier.background(bg)
                else Modifier.border(BorderStroke(1.dp, colors.cardBorder), RoundedCornerShape(100.dp))
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
    )
}



@Composable
private fun ActivityRow(row: TransactionWithContact, onClick: () -> Unit) {
    val colors = SquaredTheme.colors
    val tx = row.transaction
    val signed = tx.signedAmountMinor
    SquaredCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        cornerRadius = 16.dp,
        color = colors.nestedSurface,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ContactAvatarSquare(name = row.contactName, colorIndex = row.contactColorIndex)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    tx.note?.takeIf { it.isNotBlank() } ?: (tx.category?.label ?: "Entry"),
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 2.dp),
                ) {
                    Text(row.contactName, fontSize = 12.5.sp, color = colors.textMuted)
                    tx.category?.let {
                        Canvas(Modifier.size(3.dp)) { drawCircle(colors.textMuted) }
                        Text(it.label, fontSize = 12.5.sp, color = colors.textMuted)
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                Format.signedMoney(signed),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = if (signed >= 0) colors.accent else colors.negative,
            )
        }
    }
}
