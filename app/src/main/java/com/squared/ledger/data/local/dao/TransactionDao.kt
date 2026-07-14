package com.squared.ledger.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.squared.ledger.data.local.entity.TransactionEntity
import com.squared.ledger.data.model.TransactionWithContact
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions WHERE contactId = :contactId ORDER BY date DESC, createdAt DESC")
    fun observeForContact(contactId: String): Flow<List<TransactionEntity>>

    /** Cross-contact feed: every non-archived contact's transactions, newest first. */
    @Query(
        """
        SELECT t.*, c.name AS contactName, c.colorIndex AS contactColorIndex
        FROM transactions t
        JOIN contacts c ON c.id = t.contactId
        WHERE c.archived = 0
        ORDER BY t.date DESC, t.createdAt DESC
        """
    )
    fun observeAllWithContact(): Flow<List<TransactionWithContact>>

    @Query(
        """
        SELECT t.*, c.name AS contactName, c.colorIndex AS contactColorIndex
        FROM transactions t
        JOIN contacts c ON c.id = t.contactId
        WHERE t.id = :id
        """
    )
    fun observeWithContact(id: String): Flow<TransactionWithContact?>

    @Query("SELECT * FROM transactions WHERE contactId = :contactId ORDER BY date ASC, createdAt ASC")
    suspend fun getForContactChronological(contactId: String): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: String): TransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(transaction: TransactionEntity)

    @Delete
    suspend fun delete(transaction: TransactionEntity)

    @Query(
        """
        SELECT COALESCE(SUM(
            CASE WHEN direction IN ('I_LENT', 'I_REPAID_THEM')
                 THEN amountMinor ELSE -amountMinor END
        ), 0)
        FROM transactions WHERE contactId = :contactId
        """
    )
    suspend fun balanceFor(contactId: String): Long

    /** Search across all transactions by note text. */
    @Query("SELECT * FROM transactions WHERE note LIKE '%' || :query || '%' ORDER BY date DESC")
    fun searchByNote(query: String): Flow<List<TransactionEntity>>
}
