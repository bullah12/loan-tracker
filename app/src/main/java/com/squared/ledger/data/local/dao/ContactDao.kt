package com.squared.ledger.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.squared.ledger.data.local.entity.ContactEntity
import com.squared.ledger.data.model.ContactWithBalance
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {

    /**
     * All non-archived contacts with their live-computed net balance and most
     * recent activity. Sorting is done in the ViewModel because the user can
     * toggle between |balance| and recency.
     */
    @Query(
        """
        SELECT c.*,
               COALESCE(SUM(
                   CASE WHEN t.direction IN ('I_LENT', 'I_REPAID_THEM')
                        THEN t.amountMinor ELSE -t.amountMinor END
               ), 0) AS balanceMinor,
               MAX(t.date) AS lastActivity
        FROM contacts c
        LEFT JOIN transactions t ON t.contactId = c.id
        WHERE c.archived = 0
        GROUP BY c.id
        """
    )
    fun observeContactsWithBalances(): Flow<List<ContactWithBalance>>

    @Query(
        """
        SELECT c.*,
               COALESCE(SUM(
                   CASE WHEN t.direction IN ('I_LENT', 'I_REPAID_THEM')
                        THEN t.amountMinor ELSE -t.amountMinor END
               ), 0) AS balanceMinor,
               MAX(t.date) AS lastActivity
        FROM contacts c
        LEFT JOIN transactions t ON t.contactId = c.id
        WHERE c.id = :contactId
        GROUP BY c.id
        """
    )
    fun observeContactWithBalance(contactId: String): Flow<ContactWithBalance?>

    @Query("SELECT * FROM contacts WHERE id = :contactId")
    suspend fun getById(contactId: String): ContactEntity?

    @Query("SELECT * FROM contacts WHERE archived = 0 AND name LIKE '%' || :query || '%' ORDER BY updatedAt DESC")
    suspend fun search(query: String): List<ContactEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(contact: ContactEntity)

    @Update
    suspend fun update(contact: ContactEntity)

    @Query("UPDATE contacts SET shareToken = :token, updatedAt = :now WHERE id = :contactId")
    suspend fun setShareToken(contactId: String, token: String?, now: Long = System.currentTimeMillis())

    @Query("UPDATE contacts SET archived = :archived, updatedAt = :now WHERE id = :contactId")
    suspend fun setArchived(contactId: String, archived: Boolean, now: Long = System.currentTimeMillis())

    @Query("SELECT COUNT(*) FROM contacts WHERE archived = 0")
    suspend fun activeCount(): Int
}
