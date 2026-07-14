package com.squared.ledger.ui.detail

import android.content.Intent
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.squared.ledger.data.local.entity.TransactionEntity
import com.squared.ledger.data.model.TransactionDirection
import com.squared.ledger.ui.components.BalanceText
import com.squared.ledger.ui.components.ContactAvatar
import com.squared.ledger.util.Format

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailScreen(
    onBack: () -> Unit,
    onAddFor: (contactId: String) -> Unit,
    onOpenTransaction: (txId: String) -> Unit,
    viewModel: ContactDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val event by viewModel.events.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var showSettleDialog by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }

    LaunchedEffect(event) {
        when (val e = event) {
            is DetailEvent.ShareLink -> {
                viewModel.consumeEvent()
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "Our running ledger — always up to date: ${e.url}")
                }
                context.startActivity(Intent.createChooser(send, "Share ledger link"))
            }
            is DetailEvent.Deleted -> {
                viewModel.consumeEvent()
                val result = snackbarHostState.showSnackbar(
                    message = "Entry deleted",
                    actionLabel = "Undo",
                    withDismissAction = true,
                )
                if (result == SnackbarResult.ActionPerformed) viewModel.restoreTransaction(e.tx)
            }
            is DetailEvent.Error -> {
                viewModel.consumeEvent()
                snackbarHostState.showSnackbar(e.message)
            }
            null -> Unit
        }
    }

    val contact = state.contact?.contact
    val balance = state.contact?.balanceMinor ?: 0L

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(contact?.name.orEmpty()) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showShareDialog = true }, enabled = state.syncAvailable) {
                        Icon(Icons.Default.Share, contentDescription = "Share ledger")
                    }
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More")
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        if (state.shareUrl != null) {
                            DropdownMenuItem(
                                text = { Text("Revoke share link") },
                                leadingIcon = { Icon(Icons.Default.LinkOff, contentDescription = null) },
                                onClick = {
                                    showMenu = false
                                    viewModel.revokeShareLink()
                                },
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Archive contact") },
                            leadingIcon = { Icon(Icons.Default.Archive, contentDescription = null) },
                            onClick = {
                                showMenu = false
                                viewModel.archiveContact()
                                onBack()
                            },
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // -- Balance header ------------------------------------------------
            Card(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    contact?.let { ContactAvatar(name = it.name, colorIndex = it.colorIndex, size = 56.dp) }
                    BalanceText(balance, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        when {
                            balance > 0 -> "${contact?.name} owes you"
                            balance < 0 -> "You owe ${contact?.name}"
                            else -> "You're all squared up"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (state.shareUrl != null) {
                        Text(
                            "Live link active: ${state.shareUrl}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = { showSettleDialog = true },
                            enabled = balance != 0L,
                        ) {
                            Icon(Icons.Default.Handshake, contentDescription = null)
                            Text("  Settle up")
                        }
                        Button(onClick = { contact?.let { onAddFor(it.id) } }) {
                            Text("Add entry")
                        }
                    }
                }
            }

            // -- History (most recent first) -------------------------------------
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(state.transactions, key = { it.id }) { tx ->
                    TransactionRow(
                        tx = tx,
                        onClick = { onOpenTransaction(tx.id) },
                        onDelete = { viewModel.deleteTransaction(tx) },
                    )
                }
            }
        }
    }

    if (showSettleDialog) {
        SettleUpDialog(
            balanceMinor = balance,
            onConfirm = { amount ->
                showSettleDialog = false
                viewModel.settleUp(amount)
            },
            onDismiss = { showSettleDialog = false },
        )
    }

    if (showShareDialog) {
        ShareDialog(
            initialOwnerName = viewModel.ownerName,
            hasExistingLink = state.shareUrl != null,
            onConfirm = { name ->
                showShareDialog = false
                viewModel.generateShareLink(name)
            },
            onDismiss = { showShareDialog = false },
        )
    }
}

@Composable
private fun TransactionRow(
    tx: TransactionEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val label = when (tx.direction) {
        TransactionDirection.I_LENT -> "You lent"
        TransactionDirection.I_BORROWED -> "You borrowed"
        TransactionDirection.THEY_REPAID_ME -> "They paid you back"
        TransactionDirection.I_REPAID_THEM -> "You paid them back"
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "$label ${Format.money(tx.amountMinor)}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )
            val subtitle = buildString {
                append(Format.dateShort(tx.date))
                tx.category?.let { append("  ·  ${it.label}") }
                tx.note?.let { append("  ·  $it") }
            }
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(8.dp))
        IconButton(onClick = onDelete) {
            Icon(
                Icons.Default.Delete,
                contentDescription = "Delete entry",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SettleUpDialog(
    balanceMinor: Long,
    onConfirm: (amountMinor: Long?) -> Unit,
    onDismiss: () -> Unit,
) {
    val fullAmount = kotlin.math.abs(balanceMinor)
    var amountText by remember {
        mutableStateOf(
            if (fullAmount % 100 == 0L) (fullAmount / 100).toString()
            else "%d.%02d".format(fullAmount / 100, fullAmount % 100)
        )
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Settle up") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (balanceMinor > 0) "Log a repayment from them to you."
                    else "Log a repayment from you to them."
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount") },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val amount = Format.parseToMinor(amountText)?.coerceAtMost(fullAmount)
                onConfirm(amount)
            }) { Text("Log repayment") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun ShareDialog(
    initialOwnerName: String,
    hasExistingLink: Boolean,
    onConfirm: (ownerName: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf(initialOwnerName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (hasExistingLink) "Regenerate link" else "Share live ledger") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    (if (hasExistingLink)
                        "This creates a new link and permanently disables the old one. "
                    else "") +
                        "Anyone with the link can view this ledger (read-only) and leave " +
                        "comments or disputes. It updates live as you add entries."
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Your name on the page") },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name) }) {
                Text(if (hasExistingLink) "Regenerate" else "Create link")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
