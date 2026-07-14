package com.squared.ledger.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.squared.ledger.ui.components.Eyebrow
import com.squared.ledger.ui.components.SquaredBottomBar
import com.squared.ledger.ui.components.SquaredTab
import com.squared.ledger.ui.theme.SquaredTheme
import kotlinx.coroutines.launch

private data class SettingsRow(
    val icon: ImageVector,
    val label: String,
    val value: String = "",
    val onClick: (() -> Unit)? = null,
)

/** Settings: editable profile, grouped preference rows, and the shared nav. */
@Composable
fun SettingsScreen(
    onSelectTab: (SquaredTab) -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val colors = SquaredTheme.colors
    val ownerName by viewModel.ownerName.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showEditName by remember { mutableStateOf(false) }

    fun toast(message: String) {
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    val groups = listOf(
        "Preferences" to listOf(
            SettingsRow(Icons.Default.Payments, "Currency", viewModel.currencyLabel) {
                toast("Currency follows your device locale.")
            },
            SettingsRow(Icons.Default.Notifications, "Notifications", "On") {
                toast("Notification settings aren't available yet.")
            },
            SettingsRow(Icons.Default.DarkMode, "Appearance", "Dark") {
                toast("Squared is designed for dark mode.")
            },
        ),
        "Data" to listOf(
            SettingsRow(Icons.Default.FileUpload, "Export data") {
                toast("Export isn't available yet.")
            },
            SettingsRow(
                Icons.Default.CloudSync,
                "Backup & sync",
                if (viewModel.syncAvailable) "On" else "Off",
            ) { toast("Backup requires Firebase to be configured.") },
        ),
        "Support" to listOf(
            SettingsRow(Icons.AutoMirrored.Filled.HelpOutline, "Help center") {
                toast("Help center is coming soon.")
            },
            SettingsRow(Icons.Default.Info, "About Squared", "v0.1.0"),
        ),
    )

    Scaffold(
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = { SquaredBottomBar(selected = SquaredTab.SETTINGS, onSelect = onSelectTab) },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Text(
                "Settings",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.textPrimary,
                modifier = Modifier.padding(top = 20.dp),
            )

            ProfileCard(name = ownerName, onClick = { showEditName = true })

            groups.forEach { (label, rows) ->
                Column {
                    Eyebrow(label, color = colors.textMuted)
                    Spacer(Modifier.size(10.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .border(
                                BorderStroke(1.dp, colors.cardBorder.copy(alpha = 0.4f)),
                                RoundedCornerShape(18.dp),
                            ),
                    ) {
                        rows.forEachIndexed { index, row ->
                            SettingsRowItem(row = row, showDivider = index < rows.lastIndex)
                        }
                    }
                }
            }

            // Non-functional per product decision: the app has no account.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.nestedSurface)
                    .border(
                        BorderStroke(1.dp, colors.cardBorder.copy(alpha = 0.3f)),
                        RoundedCornerShape(18.dp),
                    )
                    .clickable { toast("Squared has no account to sign out of.") }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("Sign out", color = colors.negative, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showEditName) {
        EditNameDialog(
            current = ownerName,
            onConfirm = {
                viewModel.setOwnerName(it)
                showEditName = false
            },
            onDismiss = { showEditName = false },
        )
    }
}

@Composable
private fun ProfileCard(name: String, onClick: () -> Unit) {
    val colors = SquaredTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colors.cardSurface)
            .border(BorderStroke(1.dp, colors.cardBorder.copy(alpha = 0.5f)), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(colors.accent),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                name.trim().take(1).uppercase().ifEmpty { "?" },
                color = colors.onAccent,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(name.ifBlank { "Me" }, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            Text(
                "Local profile · tap to edit",
                fontSize = 13.sp,
                color = colors.textMuted,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = colors.textMuted)
    }
}

@Composable
private fun SettingsRowItem(row: SettingsRow, showDivider: Boolean) {
    val colors = SquaredTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.nestedSurface)
            .then(if (row.onClick != null) Modifier.clickable(onClick = row.onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.swatch),
            contentAlignment = Alignment.Center,
        ) {
            Icon(row.icon, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(14.dp))
        Text(row.label, modifier = Modifier.weight(1f), fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
        if (row.value.isNotEmpty()) {
            Text(row.value, fontSize = 13.sp, color = colors.textMuted, fontWeight = FontWeight.Medium)
        }
    }
    if (showDivider) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.cardBorder.copy(alpha = 0.4f))
        )
    }
}

@Composable
private fun EditNameDialog(current: String, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Your name") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Display name") },
                singleLine = true,
            )
        },
        confirmButton = { TextButton(onClick = { onConfirm(name) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
