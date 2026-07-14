package com.squared.ledger.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.squared.ledger.data.local.entity.TransactionEntity
import com.squared.ledger.data.model.TransactionWithContact
import com.squared.ledger.data.repository.LedgerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransactionDetailViewModel @Inject constructor(
    private val repository: LedgerRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val txId: String = checkNotNull(savedStateHandle["txId"])

    val uiState: StateFlow<TransactionWithContact?> =
        repository.observeTransaction(txId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun delete(tx: TransactionEntity) {
        viewModelScope.launch { repository.deleteTransaction(tx) }
    }

    /** "Mark as settled" clears the whole running balance with the contact. */
    fun settleUp(contactId: String) {
        viewModelScope.launch { repository.settleUp(contactId) }
    }
}
