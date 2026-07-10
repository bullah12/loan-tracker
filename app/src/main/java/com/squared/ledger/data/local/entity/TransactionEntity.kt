package com.squared.ledger.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.squared.ledger.data.model.Category
import com.squared.ledger.data.model.TransactionDirection
import java.util.UUID

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = ContactEntity::class,
            parentColumns = ["id"],
            childColumns = ["contactId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("contactId"), Index("date")],
)
data class TransactionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val contactId: String,
    /**
     * Always positive, in minor units (cents). Direction carries the sign so
     * amounts never need sign-flipping when the user edits the direction.
     */
    val amountMinor: Long,
    val direction: TransactionDirection,
    /** Epoch millis of the day the transaction happened (user-editable). */
    val date: Long,
    val note: String? = null,
    val category: Category? = null,
    /** Content URI of an attached receipt photo, if any. */
    val photoUri: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
) {
    /** Signed contribution to the contact's net balance (positive = they owe me). */
    val signedAmountMinor: Long
        get() = amountMinor * direction.sign
}
