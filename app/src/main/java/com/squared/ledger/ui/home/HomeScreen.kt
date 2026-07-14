package com.squared.ledger.ui.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.squared.ledger.data.model.ContactWithBalance
import com.squared.ledger.ui.components.ContactAvatar
import com.squared.ledger.ui.components.Eyebrow
import com.squared.ledger.ui.components.SectionHeader
import com.squared.ledger.ui.components.SquaredBottomBar
import com.squared.ledger.ui.components.SquaredCard
import com.squared.ledger.ui.components.SquaredTab
import com.squared.ledger.ui.theme.SquaredTheme
import com.squared.ledger.util.Format

/**
 * Home: a net-balance card, the people list as individual cards, a squircle
 * FAB for quick add, and the persistent bottom nav. Long-press a person to
 * quick-add against them; an undo snackbar shows after each add.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    pendingUndo: Pair<String, String>?,
    onUndoConsumed: () -> Unit,
    onAdd: () -> Unit,
    onAddFor: (contactId: String) -> Unit,
    onOpenContact: (contactId: String) -> Unit,
    onSelectTab: (SquaredTab) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val colors = SquaredTheme.colors

    LaunchedEffect(pendingUndo) {
        val (txId, contactName) = pendingUndo ?: return@LaunchedEffect
        onUndoConsumed()
        val result = snackbarHostState.showSnackbar(
            message = "Added for $contactName",
            actionLabel = "Undo",
            withDismissAction = true,
        )
        if (result == SnackbarResult.ActionPerformed) viewModel.undoAdd(txId)
    }

    Scaffold(
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = { SquaredBottomBar(selected = SquaredTab.HOME, onSelect = onSelectTab) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAdd,
                shape = RoundedCornerShape(18.dp),
                containerColor = colors.accent,
                contentColor = colors.onAccent,
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add entry")
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        "Squared",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.textPrimary,
                    )
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.swatch)
                            .combinedClickable(onClick = viewModel::toggleSort, onLongClick = {}),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.SwapVert,
                            contentDescription = when (state.sortMode) {
                                SortMode.BIGGEST_BALANCE -> "Sorting by balance — tap for recent activity"
                                SortMode.RECENT_ACTIVITY -> "Sorting by recent activity — tap for balance"
                            },
                            tint = colors.textSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            item {
                NetBalanceCard(
                    owedToMe = state.totalOwedToMe,
                    iOwe = state.totalIOwe,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                )
            }

            item {
                SectionHeader(
                    title = "People",
                    trailing = "${state.contacts.size} ${if (state.contacts.size == 1) "person" else "people"}",
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 12.dp),
                )
            }

            if (state.contacts.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text("No entries yet", color = colors.textPrimary, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Tap + to log your first loan in seconds.",
                            color = colors.textMuted,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            } else {
                items(state.contacts, key = { it.contact.id }) { item ->
                    PersonCard(
                        item = item,
                        onClick = { onOpenContact(item.contact.id) },
                        onLongClick = { onAddFor(item.contact.id) },
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun NetBalanceCard(owedToMe: Long, iOwe: Long, modifier: Modifier = Modifier) {
    val colors = SquaredTheme.colors
    val net = owedToMe - iOwe
    SquaredCard(modifier = modifier.fillMaxWidth(), contentPadding = PaddingValues(24.dp)) {
        Column {
            Text("Net balance", color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
            Text(
                Format.signedMoney(net),
                style = MaterialTheme.typography.displaySmall,
                color = if (net >= 0) colors.accent else colors.negative,
                modifier = Modifier.padding(top = 4.dp),
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp, bottom = 20.dp)
                    .height(1.dp)
                    .background(colors.cardBorder.copy(alpha = 0.4f))
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                BalanceColumn(
                    label = "Owed to you",
                    value = Format.moneyAbs(owedToMe),
                    valueColor = colors.accent,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    Modifier
                        .padding(horizontal = 20.dp)
                        .width(1.dp)
                        .height(40.dp)
                        .background(colors.cardBorder.copy(alpha = 0.4f))
                )
                BalanceColumn(
                    label = "You owe",
                    value = Format.moneyAbs(iOwe),
                    valueColor = colors.negative,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun BalanceColumn(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Eyebrow(label, color = SquaredTheme.colors.textMuted)
        Text(
            value,
            style = MaterialTheme.typography.titleLarge,
            color = valueColor,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PersonCard(
    item: ContactWithBalance,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SquaredTheme.colors
    SquaredCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        color = colors.nestedSurface,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(onClick = onClick, onLongClick = onLongClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ContactAvatar(name = item.contact.name, colorIndex = item.contact.colorIndex)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.contact.name, style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
                Text(
                    item.lastActivity?.let { "Last activity ${Format.dateShort(it)}" } ?: "No entries",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End) {
                val amountColor = when {
                    item.balanceMinor > 0 -> colors.accent
                    item.balanceMinor < 0 -> colors.negative
                    else -> colors.textMuted
                }
                Text(
                    Format.moneyAbs(item.balanceMinor),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = amountColor,
                )
                Text(
                    when {
                        item.balanceMinor > 0 -> "owes you"
                        item.balanceMinor < 0 -> "you owe"
                        else -> "settled"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
    }
}
