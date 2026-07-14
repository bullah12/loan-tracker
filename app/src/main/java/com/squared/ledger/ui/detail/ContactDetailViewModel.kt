package com.squared.ledger.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.squared.ledger.data.local.entity.TransactionEntity
import com.squared.ledger.data.model.ContactWithBalance
import com.squared.ledger.data.repository.LedgerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ContactDetailUiState(
    val contact: ContactWithBalance? = null,
    val transactions: List<TransactionEntity> = emptyList(),
    val shareUrl: String? = null,
    val syncAvailable: Boolean = false,
)

sealed interface DetailEvent {
    /** Fresh link created/regenerated — open the system share sheet. */
    data class ShareLink(val url: String) : DetailEvent
    data class Deleted(val tx: TransactionEntity) : DetailEvent
    data class Error(val message: String) : DetailEvent
}

@HiltViewModel
class ContactDetailViewModel @Inject constructor(
    private val repository: LedgerRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val contactId: String = checkNotNull(savedStateHandle["contactId"])

    val uiState: StateFlow<ContactDetailUiState> =
        combine(
            repository.observeContact(contactId),
            repository.observeTransactions(contactId),
        ) { contact, transactions ->
            ContactDetailUiState(
                contact = contact,
                transactions = transactions,
                shareUrl = contact?.contact?.let(repository::shareUrlFor),
                syncAvailable = repository.syncAvailable,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ContactDetailUiState())

    private val _events = MutableStateFlow<DetailEvent?>(null)
    val events: StateFlow<DetailEvent?> = _events.asStateFlow()

    var ownerName: String
        get() = repository.ownerDisplayName
        set(value) {
            repository.ownerDisplayName = value
        }

    fun deleteTransaction(tx: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(tx)
            _events.value = DetailEvent.Deleted(tx)
        }
    }

    fun restoreTransaction(tx: TransactionEntity) {
        viewModelScope.launch { repository.restoreTransaction(tx) }
    }

    fun settleUp(amountMinor: Long? = null) {
        viewModelScope.launch { repository.settleUp(contactId, amountMinor) }
    }

    /** Creates a new link (revoking any previous one) and emits it for sharing. */
    fun generateShareLink(ownerNameInput: String) {
        ownerName = ownerNameInput
        viewModelScope.launch {
            runCatching { repository.shareContact(contactId) }
                .onSuccess { _events.value = DetailEvent.ShareLink(it) }
                .onFailure {
                    _events.value = DetailEvent.Error(
                        "Couldn't create link — check your connection and Firebase setup."
                    )
                }
        }
    }

    fun revokeShareLink() {
        viewModelScope.launch { repository.revokeShare(contactId) }
    }

    fun archiveContact() {
        viewModelScope.launch { repository.archiveContact(contactId) }
    }

    fun consumeEvent() {
        _events.value = null
    }
}
