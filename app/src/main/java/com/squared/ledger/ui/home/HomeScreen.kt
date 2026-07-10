package com.squared.ledger.ui.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.squared.ledger.data.model.ContactWithBalance
import com.squared.ledger.ui.components.BalanceText
import com.squared.ledger.ui.components.ContactAvatar
import com.squared.ledger.ui.theme.LocalBalanceColors
import com.squared.ledger.util.Format

/**
 * Home: totals header, contact list (toggleable sort), FAB for quick add,
 * long-press a contact to quick-add against them, undo snackbar after adds.
 *
 * [pendingUndo] is the (txId, contactName) posted back by QuickAdd via the
 * nav back-stack entry; consuming it shows the snackbar exactly once.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    pendingUndo: Pair<String, String>?,
    onUndoConsumed: () -> Unit,
    onAdd: () -> Unit,
    onAddFor: (contactId: String) -> Unit,
    onOpenContact: (contactId: String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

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
        topBar = {
            TopAppBar(
                title = { Text("Squared") },
                actions = {
                    IconButton(onClick = viewModel::toggleSort) {
                        Icon(
                            Icons.Default.SwapVert,
                            contentDescription = when (state.sortMode) {
                                SortMode.BIGGEST_BALANCE -> "Sorting by balance — tap for recent activity"
                                SortMode.RECENT_ACTIVITY -> "Sorting by recent activity — tap for balance"
                            },
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = "Add entry")
            }
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TotalsHeader(owedToMe = state.totalOwedToMe, iOwe = state.totalIOwe)

            if (state.contacts.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text("No entries yet", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Tap + to log your first loan in seconds.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(state.contacts, key = { it.contact.id }) { item ->
                        ContactRow(
                            item = item,
                            modifier = Modifier.combinedClickable(
                                onClick = { onOpenContact(item.contact.id) },
                                onLongClick = { onAddFor(item.contact.id) },
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TotalsHeader(owedToMe: Long, iOwe: Long) {
    val colors = LocalBalanceColors.current
    Card(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("You are owed", style = MaterialTheme.typography.labelMedium)
                Text(
                    Format.money(owedToMe),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.positive,
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("You owe", style = MaterialTheme.typography.labelMedium)
                Text(
                    Format.money(iOwe),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.negative,
                )
            }
        }
    }
}

@Composable
private fun ContactRow(item: ContactWithBalance, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ContactAvatar(name = item.contact.name, colorIndex = item.contact.colorIndex)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(item.contact.name, style = MaterialTheme.typography.bodyLarge)
            Text(
                item.lastActivity?.let { "Last activity ${Format.dateShort(it)}" } ?: "No entries",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            BalanceText(item.balanceMinor)
            Text(
                when {
                    item.balanceMinor > 0 -> "owes you"
                    item.balanceMinor < 0 -> "you owe"
                    else -> "settled"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
