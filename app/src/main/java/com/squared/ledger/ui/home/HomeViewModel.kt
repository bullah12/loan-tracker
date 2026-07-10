package com.squared.ledger.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.squared.ledger.data.model.ContactWithBalance
import com.squared.ledger.data.repository.LedgerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.abs

enum class SortMode { BIGGEST_BALANCE, RECENT_ACTIVITY }

data class HomeUiState(
    val contacts: List<ContactWithBalance> = emptyList(),
    val sortMode: SortMode = SortMode.BIGGEST_BALANCE,
    /** Sum of positive balances (what others owe me), minor units. */
    val totalOwedToMe: Long = 0,
    /** Sum of negative balances as a positive number (what I owe), minor units. */
    val totalIOwe: Long = 0,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: LedgerRepository,
) : ViewModel() {

    private val sortMode = MutableStateFlow(SortMode.BIGGEST_BALANCE)

    val uiState: StateFlow<HomeUiState> =
        combine(repository.observeContacts(), sortMode) { contacts, sort ->
            val sorted = when (sort) {
                SortMode.BIGGEST_BALANCE -> contacts.sortedByDescending { abs(it.balanceMinor) }
                SortMode.RECENT_ACTIVITY -> contacts.sortedByDescending { it.lastActivity ?: 0 }
            }
            HomeUiState(
                contacts = sorted,
                sortMode = sort,
                totalOwedToMe = contacts.filter { it.balanceMinor > 0 }.sumOf { it.balanceMinor },
                totalIOwe = -contacts.filter { it.balanceMinor < 0 }.sumOf { it.balanceMinor },
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun toggleSort() {
        sortMode.value = when (sortMode.value) {
            SortMode.BIGGEST_BALANCE -> SortMode.RECENT_ACTIVITY
            SortMode.RECENT_ACTIVITY -> SortMode.BIGGEST_BALANCE
        }
    }

    /** Undo for the "Added" snackbar after a quick add. */
    fun undoAdd(transactionId: String) {
        viewModelScope.launch {
            repository.getTransaction(transactionId)?.let { repository.deleteTransaction(it) }
        }
    }
}
