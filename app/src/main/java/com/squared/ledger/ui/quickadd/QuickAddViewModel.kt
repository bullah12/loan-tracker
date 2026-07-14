package com.squared.ledger.ui.quickadd

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.squared.ledger.data.local.entity.ContactEntity
import com.squared.ledger.data.local.entity.TransactionEntity
import com.squared.ledger.data.model.Category
import com.squared.ledger.data.model.TransactionDirection
import com.squared.ledger.data.repository.LedgerRepository
import com.squared.ledger.util.Format
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuickAddUiState(
    /** Contact search box text; also the name used if creating a new contact. */
    val contactQuery: String = "",
    val selectedContact: ContactEntity? = null,
    /** Recent-first suggestions matching the query (or just recents when empty). */
    val suggestions: List<ContactEntity> = emptyList(),
    val amountText: String = "",
    val direction: TransactionDirection = TransactionDirection.I_LENT,
    val note: String = "",
    val category: Category? = null,
    val dateMillis: Long = System.currentTimeMillis(),
    /** Non-null when editing an existing transaction instead of adding. */
    val editingTransactionId: String? = null,
    val saving: Boolean = false,
) {
    val amountMinor: Long? get() = Format.parseToMinor(amountText)
    val canSave: Boolean
        get() = !saving && amountMinor != null &&
            (selectedContact != null || contactQuery.isNotBlank())
}

/** One-shot result the screen reacts to (pop back + undo snackbar payload). */
sealed interface QuickAddEvent {
    data class Saved(val transaction: TransactionEntity, val contactName: String) : QuickAddEvent
}

@HiltViewModel
class QuickAddViewModel @Inject constructor(
    private val repository: LedgerRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuickAddUiState())
    val uiState: StateFlow<QuickAddUiState> = _uiState.asStateFlow()

    private val _events = MutableStateFlow<QuickAddEvent?>(null)
    val events: StateFlow<QuickAddEvent?> = _events.asStateFlow()

    init {
        val presetContactId: String? = savedStateHandle["contactId"]
        val editTxId: String? = savedStateHandle["txId"]
        viewModelScope.launch {
            refreshSuggestions("")
            if (presetContactId != null) {
                repository.observeContact(presetContactId).first()?.let { cwb ->
                    _uiState.value = _uiState.value.copy(
                        selectedContact = cwb.contact,
                        contactQuery = cwb.contact.name,
                    )
                }
            }
            if (editTxId != null) loadForEdit(editTxId)
        }
    }

    private suspend fun loadForEdit(txId: String) {
        val tx = repository.getTransaction(txId) ?: return
        val contact = repository.observeContact(tx.contactId).first()?.contact
        _uiState.value = _uiState.value.copy(
            editingTransactionId = tx.id,
            selectedContact = contact,
            contactQuery = contact?.name.orEmpty(),
            amountText = if (tx.amountMinor % 100 == 0L) (tx.amountMinor / 100).toString()
            else "%d.%02d".format(tx.amountMinor / 100, tx.amountMinor % 100),
            direction = tx.direction,
            note = tx.note.orEmpty(),
            category = tx.category,
            dateMillis = tx.date,
        )
    }

    fun onContactQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(contactQuery = query, selectedContact = null)
        viewModelScope.launch { refreshSuggestions(query) }
    }

    fun onContactSelected(contact: ContactEntity) {
        _uiState.value = _uiState.value.copy(
            selectedContact = contact,
            contactQuery = contact.name,
            suggestions = emptyList(),
        )
    }

    private suspend fun refreshSuggestions(query: String) {
        val matches = repository.searchContacts(query.trim())
        // Recent contacts first: reuse home ordering by last activity.
        val recencyRank = repository.observeContacts().first()
            .sortedByDescending { it.lastActivity ?: 0 }
            .mapIndexed { index, cwb -> cwb.contact.id to index }
            .toMap()
        _uiState.value = _uiState.value.copy(
            suggestions = matches.sortedBy { recencyRank[it.id] ?: Int.MAX_VALUE }.take(6)
        )
    }

    fun onAmountChange(text: String) {
        // Keep input clean: digits and at most one separator with 2 decimals.
        if (text.isEmpty() || Format.parseToMinor(text) != null || text == "0" ||
            text.endsWith(".") && text.count { it == '.' } == 1
        ) {
            _uiState.value = _uiState.value.copy(amountText = text)
        }
    }

    fun onDirectionChange(direction: TransactionDirection) {
        _uiState.value = _uiState.value.copy(direction = direction)
    }

    fun onNoteChange(note: String) {
        _uiState.value = _uiState.value.copy(note = note)
    }

    fun onCategoryChange(category: Category?) {
        _uiState.value = _uiState.value.copy(category = category)
    }

    fun onDateChange(dateMillis: Long) {
        _uiState.value = _uiState.value.copy(dateMillis = dateMillis)
    }

    /**
     * Saves and emits [QuickAddEvent.Saved] immediately — no confirmation
     * dialog; the home screen shows an Undo snackbar instead.
     */
    fun save() {
        val state = _uiState.value
        val amount = state.amountMinor ?: return
        if (!state.canSave) return
        _uiState.value = state.copy(saving = true)
        viewModelScope.launch {
            val contact = state.selectedContact
                ?: repository.searchContacts(state.contactQuery.trim())
                    .firstOrNull { it.name.equals(state.contactQuery.trim(), ignoreCase = true) }
                ?: repository.createContact(state.contactQuery)

            val existing = state.editingTransactionId?.let { repository.getTransaction(it) }
            val tx = (existing ?: TransactionEntity(
                contactId = contact.id,
                amountMinor = amount,
                direction = state.direction,
                date = state.dateMillis,
            )).copy(
                contactId = contact.id,
                amountMinor = amount,
                direction = state.direction,
                date = state.dateMillis,
                note = state.note.trim().ifEmpty { null },
                category = state.category,
            )
            if (existing != null) repository.updateTransaction(tx)
            else repository.addTransaction(tx)
            _events.value = QuickAddEvent.Saved(tx, contact.name)
        }
    }

    fun consumeEvent() {
        _events.value = null
    }
}
