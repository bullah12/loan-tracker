package com.squared.ledger.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val phoneNumber: String? = null,
    /** Index into the avatar color palette (see ui/theme/Color.kt). */
    val colorIndex: Int = 0,
    val archived: Boolean = false,
    /**
     * Token of the currently active shareable ledger link, or null if this
     * contact's ledger is not shared. The Firestore document lives at
     * `ledgers/{shareToken}`; regenerating the link deletes the old document
     * so stale URLs stop resolving.
     */
    val shareToken: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)
