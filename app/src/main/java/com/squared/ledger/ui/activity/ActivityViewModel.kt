package com.squared.ledger.ui.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.squared.ledger.data.model.TransactionDirection
import com.squared.ledger.data.model.TransactionWithContact
import com.squared.ledger.data.repository.LedgerRepository
import com.squared.ledger.util.Format
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

enum class ActivityFilter(val label: String) {
    ALL("All"),
    LENT("Lent"),
    BORROWED("Borrowed"),
    SETTLED("Settled"),
}

/** A day-labelled bucket of transactions for the feed. */
data class ActivityGroup(
    /** Stable ISO date key ("2026-07-14"); unique per day, unlike [header]. */
    val key: String,
    val header: String,
    val items: List<TransactionWithContact>,
)

data class ActivityUiState(
    val filter: ActivityFilter = ActivityFilter.ALL,
    val groups: List<ActivityGroup> = emptyList(),
)

@HiltViewModel
class ActivityViewModel @Inject constructor(
    repository: LedgerRepository,
) : ViewModel() {

    private val filter = MutableStateFlow(ActivityFilter.ALL)

    val uiState: StateFlow<ActivityUiState> =
        combine(repository.observeAllTransactions(), filter) { all, active ->
            val filtered = all.filter { matches(it, active) }
            ActivityUiState(filter = active, groups = groupByDay(filtered))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ActivityUiState())

    fun setFilter(value: ActivityFilter) {
        filter.value = value
    }

    private fun matches(row: TransactionWithContact, filter: ActivityFilter): Boolean =
        when (filter) {
            ActivityFilter.ALL -> true
            ActivityFilter.LENT -> row.transaction.direction == TransactionDirection.I_LENT
            ActivityFilter.BORROWED -> row.transaction.direction == TransactionDirection.I_BORROWED
            ActivityFilter.SETTLED -> row.transaction.direction.isRepayment
        }

    /** Rows arrive newest-first; keep that order and bucket into contiguous days. */
    private fun groupByDay(rows: List<TransactionWithContact>): List<ActivityGroup> =
        rows.groupBy { Format.toLocalDate(it.transaction.date) }
            .map { (date, items) ->
                ActivityGroup(
                    key = date.toString(),
                    header = Format.dateHeader(Format.fromLocalDate(date)),
                    items = items,
                )
            }
}
