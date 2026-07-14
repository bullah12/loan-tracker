package com.squared.ledger.data.repository

import android.content.Context
import com.squared.ledger.data.local.dao.ContactDao
import com.squared.ledger.data.local.dao.TransactionDao
import com.squared.ledger.data.local.entity.ContactEntity
import com.squared.ledger.data.local.entity.TransactionEntity
import com.squared.ledger.data.model.ContactWithBalance
import com.squared.ledger.data.model.TransactionDirection
import com.squared.ledger.data.model.TransactionWithContact
import com.squared.ledger.data.remote.LedgerSyncService
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.util.Currency
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single entry point for all ledger mutations. Room is the on-device source
 * of truth; whenever a mutation touches a contact whose ledger is shared,
 * the Firestore snapshot is republished fire-and-forget so the share link
 * stays live without ever blocking the (speed-critical) local save.
 */
@Singleton
class LedgerRepository @Inject constructor(
    private val contactDao: ContactDao,
    private val transactionDao: TransactionDao,
    private val sync: LedgerSyncService,
    private val appScope: CoroutineScope,
    @ApplicationContext context: Context,
) {
    private val prefs = context.getSharedPreferences("squared_prefs", Context.MODE_PRIVATE)

    val syncAvailable: Boolean get() = sync.isAvailable

    // ---- Reads -------------------------------------------------------------

    fun observeContacts(): Flow<List<ContactWithBalance>> =
        contactDao.observeContactsWithBalances()

    fun observeContact(contactId: String): Flow<ContactWithBalance?> =
        contactDao.observeContactWithBalance(contactId)

    fun observeTransactions(contactId: String): Flow<List<TransactionEntity>> =
        transactionDao.observeForContact(contactId)

    /** Cross-contact activity feed (newest first). */
    fun observeAllTransactions(): Flow<List<TransactionWithContact>> =
        transactionDao.observeAllWithContact()

    /** A single transaction plus its contact's display fields. */
    fun observeTransaction(id: String): Flow<TransactionWithContact?> =
        transactionDao.observeWithContact(id)

    suspend fun searchContacts(query: String): List<ContactEntity> =
        contactDao.search(query)

    suspend fun getTransaction(id: String): TransactionEntity? =
        transactionDao.getById(id)

    suspend fun getContact(id: String): ContactEntity? =
        contactDao.getById(id)

    // ---- Contact mutations -------------------------------------------------

    suspend fun createContact(name: String, phoneNumber: String? = null): ContactEntity {
        val contact = ContactEntity(
            name = name.trim(),
            phoneNumber = phoneNumber,
            colorIndex = (contactDao.activeCount()) % AVATAR_PALETTE_SIZE,
        )
        contactDao.upsert(contact)
        return contact
    }

    suspend fun archiveContact(contactId: String, archived: Boolean = true) {
        contactDao.setArchived(contactId, archived)
    }

    // ---- Transaction mutations ----------------------------------------------

    suspend fun addTransaction(tx: TransactionEntity) {
        transactionDao.upsert(tx)
        republishIfShared(tx.contactId)
    }

    suspend fun updateTransaction(tx: TransactionEntity) {
        transactionDao.upsert(tx.copy(updatedAt = System.currentTimeMillis()))
        republishIfShared(tx.contactId)
    }

    /** Returns the deleted entity so callers can offer snackbar undo. */
    suspend fun deleteTransaction(tx: TransactionEntity): TransactionEntity {
        transactionDao.delete(tx)
        republishIfShared(tx.contactId)
        return tx
    }

    suspend fun restoreTransaction(tx: TransactionEntity) {
        transactionDao.upsert(tx)
        republishIfShared(tx.contactId)
    }

    /**
     * Logs a repayment that reduces the current balance by [amountMinor]
     * (full balance by default). Direction depends on who owes whom.
     */
    suspend fun settleUp(contactId: String, amountMinor: Long? = null, note: String? = null) {
        val balance = transactionDao.balanceFor(contactId)
        if (balance == 0L) return
        val amount = amountMinor ?: kotlin.math.abs(balance)
        val direction =
            if (balance > 0) TransactionDirection.THEY_REPAID_ME
            else TransactionDirection.I_REPAID_THEM
        addTransaction(
            TransactionEntity(
                contactId = contactId,
                amountMinor = amount,
                direction = direction,
                date = System.currentTimeMillis(),
                note = note ?: "Settled up",
            )
        )
    }

    // ---- Share links ---------------------------------------------------------

    var ownerDisplayName: String
        get() = prefs.getString(KEY_OWNER_NAME, null) ?: "Me"
        set(value) {
            prefs.edit().putString(KEY_OWNER_NAME, value.trim().ifEmpty { "Me" }).apply()
        }

    /**
     * Creates (or regenerates) the share link for a contact and returns the
     * URL. Regenerating first revokes the old Firestore document so previously
     * shared URLs stop working.
     */
    suspend fun shareContact(contactId: String): String {
        val contact = contactDao.getById(contactId) ?: error("Unknown contact")
        contact.shareToken?.let { old -> runCatching { sync.revoke(old) } }
        val token = sync.newShareToken()
        contactDao.setShareToken(contactId, token)
        publishSnapshot(contactId, token)
        return sync.shareUrl(token)
    }

    suspend fun revokeShare(contactId: String) {
        val contact = contactDao.getById(contactId) ?: return
        contact.shareToken?.let { runCatching { sync.revoke(it) } }
        contactDao.setShareToken(contactId, null)
    }

    fun shareUrlFor(contact: ContactEntity): String? =
        contact.shareToken?.let { sync.shareUrl(it) }

    private fun republishIfShared(contactId: String) {
        if (!sync.isAvailable) return
        appScope.launch {
            val contact = contactDao.getById(contactId) ?: return@launch
            val token = contact.shareToken ?: return@launch
            runCatching { publishSnapshot(contactId, token) }
        }
    }

    private suspend fun publishSnapshot(contactId: String, token: String) {
        val contact = contactDao.getById(contactId) ?: return
        sync.publish(
            token = token,
            ownerName = ownerDisplayName,
            contact = contact,
            transactions = transactionDao.getForContactChronological(contactId),
            balanceMinor = transactionDao.balanceFor(contactId),
            currencyCode = runCatching { Currency.getInstance(Locale.getDefault()).currencyCode }
                .getOrDefault("USD"),
        )
    }

    companion object {
        const val AVATAR_PALETTE_SIZE = 8
        private const val KEY_OWNER_NAME = "owner_display_name"
    }
}
