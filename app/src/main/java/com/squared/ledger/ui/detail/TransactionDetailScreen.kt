package com.squared.ledger.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.squared.ledger.data.model.TransactionDirection
import com.squared.ledger.ui.components.ContactAvatar
import com.squared.ledger.ui.components.StatusPill
import com.squared.ledger.ui.theme.SquaredTheme
import com.squared.ledger.util.Format

/**
 * Single-transaction detail: who, how much, and the particulars, with Edit /
 * Delete and a "Mark as settled" primary action (settles the running balance
 * with that contact via the existing repository method).
 */
@Composable
fun TransactionDetailScreen(
    onBack: () -> Unit,
    onEdit: (contactId: String, txId: String) -> Unit,
    viewModel: TransactionDetailViewModel = hiltViewModel(),
) {
    val row by viewModel.uiState.collectAsState()
    val colors = SquaredTheme.colors
    val data = row

    if (data == null) {
        Box(Modifier.fillMaxSize().background(colors.background))
        return
    }

    val tx = data.transaction
    val signed = tx.signedAmountMinor
    val amountColor = if (signed >= 0) colors.accent else colors.negative
    val (pillLabel, pillPositive) = when (tx.direction) {
        TransactionDirection.I_LENT -> "Owes you" to true
        TransactionDirection.I_BORROWED -> "You owe" to false
        TransactionDirection.THEY_REPAID_ME -> "Repayment" to true
        TransactionDirection.I_REPAID_THEM -> "Repayment" to false
    }
    val directionLabel = when (tx.direction) {
        TransactionDirection.I_LENT -> "You lent"
        TransactionDirection.I_BORROWED -> "You borrowed"
        TransactionDirection.THEY_REPAID_ME -> "They paid you back"
        TransactionDirection.I_REPAID_THEM -> "You paid them back"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState()),
    ) {
        // -- Header ---------------------------------------------------------
        Row(
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.swatch)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Text("Transaction details", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
        }

        // -- Hero -----------------------------------------------------------
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ContactAvatar(name = data.contactName, colorIndex = data.contactColorIndex, size = 64.dp)
            Text(
                data.contactName,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
                modifier = Modifier.padding(top = 14.dp),
            )
            Text(
                Format.signedMoney(signed),
                style = MaterialTheme.typography.headlineMedium,
                color = amountColor,
                modifier = Modifier.padding(top = 10.dp),
            )
            Spacer(Modifier.height(10.dp))
            StatusPill(text = pillLabel, positive = pillPositive)
        }

        // -- Particulars ----------------------------------------------------
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 20.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(colors.nestedSurface)
                .border(BorderStroke(1.dp, colors.cardBorder.copy(alpha = 0.4f)), RoundedCornerShape(20.dp))
                .padding(vertical = 6.dp, horizontal = 4.dp),
        ) {
            val rows = listOf(
                "Direction" to directionLabel,
                "Amount" to Format.money(tx.amountMinor),
                "Category" to (tx.category?.label ?: "General"),
                "Date" to Format.date(tx.date),
                "Note" to (tx.note?.takeIf { it.isNotBlank() } ?: "—"),
            )
            rows.forEachIndexed { index, (label, value) ->
                DetailRow(label = label, value = value)
                if (index < rows.lastIndex) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(colors.cardBorder.copy(alpha = 0.35f))
                    )
                }
            }
        }

        Spacer(Modifier.height(28.dp))

        // -- Actions --------------------------------------------------------
        Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryAction(
                    label = "Edit",
                    modifier = Modifier.weight(1f),
                    onClick = { onEdit(tx.contactId, tx.id) },
                )
                SecondaryAction(
                    label = "Delete",
                    modifier = Modifier.weight(1f),
                    textColor = colors.negative,
                    onClick = {
                        viewModel.delete(tx)
                        onBack()
                    },
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.accent)
                    .clickable {
                        viewModel.settleUp(tx.contactId)
                        onBack()
                    }
                    .padding(vertical = 15.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("Mark as settled", color = colors.onAccent, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    val colors = SquaredTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, fontSize = 13.5.sp, color = colors.textSecondary, fontWeight = FontWeight.Medium)
        Spacer(Modifier.width(16.dp))
        Text(
            value,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun SecondaryAction(
    label: String,
    modifier: Modifier = Modifier,
    textColor: androidx.compose.ui.graphics.Color = SquaredTheme.colors.textPrimary,
    onClick: () -> Unit,
) {
    val colors = SquaredTheme.colors
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(colors.cardSurface)
            .border(BorderStroke(1.dp, colors.cardBorder.copy(alpha = 0.5f)), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = textColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}
