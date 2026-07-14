package com.squared.ledger.data.model

import androidx.room.Embedded
import com.squared.ledger.data.local.entity.TransactionEntity

/**
 * A transaction joined with the display fields of its contact — the row
 * projection backing the cross-contact Activity feed and Transaction Detail.
 */
data class TransactionWithContact(
    @Embedded val transaction: TransactionEntity,
    val contactName: String,
    val contactColorIndex: Int,
)
