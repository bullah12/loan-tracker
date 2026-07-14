package com.squared.ledger.ui.settings

import androidx.lifecycle.ViewModel
import com.squared.ledger.data.repository.LedgerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Currency
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: LedgerRepository,
) : ViewModel() {

    private val _ownerName = MutableStateFlow(repository.ownerDisplayName)
    val ownerName: StateFlow<String> = _ownerName.asStateFlow()

    val syncAvailable: Boolean get() = repository.syncAvailable

    /** "$ USD" / "£ GBP" — driven by the device locale's currency. */
    val currencyLabel: String = runCatching {
        val currency = Currency.getInstance(Locale.getDefault())
        "${currency.symbol} ${currency.currencyCode}"
    }.getOrDefault("—")

    fun setOwnerName(name: String) {
        repository.ownerDisplayName = name
        _ownerName.value = repository.ownerDisplayName
    }
}
