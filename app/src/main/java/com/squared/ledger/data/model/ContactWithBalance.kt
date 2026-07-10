package com.squared.ledger.data.model

import androidx.room.Embedded
import com.squared.ledger.data.local.entity.ContactEntity

/**
 * Row projection for the home list: the contact plus its live-computed
 * balance. The balance is never stored — it is always the SUM over the
 * transactions table, so it cannot drift out of sync.
 */
data class ContactWithBalance(
    @Embedded val contact: ContactEntity,
    /** Positive = they owe me, negative = I owe them. Minor units. */
    val balanceMinor: Long,
    /** Date (epoch millis) of the most recent transaction, or null if none. */
    val lastActivity: Long?,
)
