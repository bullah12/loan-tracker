package com.squared.ledger.ui.quickadd

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.squared.ledger.data.local.entity.TransactionEntity
import com.squared.ledger.data.model.Category
import com.squared.ledger.data.model.TransactionDirection
import com.squared.ledger.util.Format

/**
 * The speed-critical screen: preselected contact when launched from a
 * long-press, recents-first autocomplete otherwise, numeric keypad focused
 * as soon as a contact is chosen, big direction buttons, save-and-pop with
 * no confirmation. Editing an existing transaction reuses the same screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddScreen(
    onSaved: (tx: TransactionEntity, contactName: String) -> Unit,
    onClose: () -> Unit,
    viewModel: QuickAddViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val event by viewModel.events.collectAsState()

    LaunchedEffect(event) {
        (event as? QuickAddEvent.Saved)?.let {
            viewModel.consumeEvent()
            onSaved(it.transaction, it.contactName)
        }
    }

    val amountFocus = remember { FocusRequester() }
    val contactFocus = remember { FocusRequester() }
    var focusedAmountOnce by remember { mutableStateOf(false) }

    // Focus straight into the amount pad when the contact is already known,
    // otherwise into the contact field.
    LaunchedEffect(state.selectedContact, state.editingTransactionId) {
        if (!focusedAmountOnce && state.selectedContact != null) {
            amountFocus.requestFocus()
            focusedAmountOnce = true
        }
    }
    LaunchedEffect(Unit) {
        if (state.selectedContact == null) contactFocus.requestFocus()
    }

    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.let { spoken ->
                    viewModel.onNoteChange(
                        if (state.note.isBlank()) spoken else "${state.note} $spoken"
                    )
                }
        }
    }

    var showDatePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.editingTransactionId != null) "Edit entry" else "Add entry") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // -- Contact ------------------------------------------------------
            OutlinedTextField(
                value = state.contactQuery,
                onValueChange = viewModel::onContactQueryChange,
                label = { Text("Who") },
                placeholder = { Text("Name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(contactFocus),
                supportingText = if (state.selectedContact == null && state.contactQuery.isNotBlank())
                    ({ Text("New contact \"${state.contactQuery.trim()}\" will be created") })
                else null,
            )
            if (state.selectedContact == null && state.suggestions.isNotEmpty()) {
                LazyColumn(modifier = Modifier.height((state.suggestions.size.coerceAtMost(4) * 48).dp)) {
                    items(state.suggestions, key = { it.id }) { contact ->
                        TextButton(
                            onClick = {
                                viewModel.onContactSelected(contact)
                                amountFocus.requestFocus()
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                contact.name,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Start,
                            )
                        }
                    }
                }
            }

            // -- Amount -------------------------------------------------------
            OutlinedTextField(
                value = state.amountText,
                onValueChange = viewModel::onAmountChange,
                label = { Text("Amount") },
                singleLine = true,
                textStyle = MaterialTheme.typography.headlineMedium,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { if (state.canSave) viewModel.save() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(amountFocus),
            )

            // -- Direction: big, tappable, no dropdown -------------------------
            Text("What happened?", style = MaterialTheme.typography.labelLarge)
            DirectionGrid(selected = state.direction, onSelect = viewModel::onDirectionChange)

            // -- Note with voice input -----------------------------------------
            OutlinedTextField(
                value = state.note,
                onValueChange = viewModel::onNoteChange,
                label = { Text("Note (optional)") },
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(
                            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
                        )
                        runCatching { speechLauncher.launch(intent) }
                    }) {
                        Icon(Icons.Default.Mic, contentDescription = "Dictate note")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )

            // -- Category (optional, single row of chips) ----------------------
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Category.entries.take(4).forEach { cat ->
                    FilterChip(
                        selected = state.category == cat,
                        onClick = {
                            viewModel.onCategoryChange(if (state.category == cat) null else cat)
                        },
                        label = { Text(cat.label) },
                    )
                }
            }

            // -- Date (defaults to today) --------------------------------------
            AssistChip(
                onClick = { showDatePicker = true },
                label = { Text(Format.date(state.dateMillis)) },
                leadingIcon = { Icon(Icons.Default.Event, contentDescription = null) },
            )

            Button(
                onClick = viewModel::save,
                enabled = state.canSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Text(
                    if (state.editingTransactionId != null) "  Save changes" else "  Save",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = state.dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let(viewModel::onDateChange)
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun DirectionGrid(
    selected: TransactionDirection,
    onSelect: (TransactionDirection) -> Unit,
) {
    val options = listOf(
        TransactionDirection.I_LENT to "I lent",
        TransactionDirection.I_BORROWED to "I borrowed",
        TransactionDirection.THEY_REPAID_ME to "They paid me back",
        TransactionDirection.I_REPAID_THEM to "I paid them back",
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { (direction, label) ->
                    val isSelected = direction == selected
                    val modifier = Modifier
                        .weight(1f)
                        .height(64.dp)
                    if (isSelected) {
                        Button(onClick = { onSelect(direction) }, modifier = modifier) {
                            Text(label, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        OutlinedButton(onClick = { onSelect(direction) }, modifier = modifier) {
                            Text(label, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}
