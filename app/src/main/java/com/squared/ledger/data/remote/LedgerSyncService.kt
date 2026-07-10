package com.squared.ledger.data.remote

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.squared.ledger.data.local.entity.ContactEntity
import com.squared.ledger.data.local.entity.TransactionEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Publishes read-only ledger snapshots to Firestore for the shareable-link
 * feature. The document ID is an unguessable random token, which is the whole
 * access-control story for readers (plus Firestore rules that make ledgers
 * read-only to everyone but the owner).
 *
 * The rest of the app never depends on Firebase being configured: if
 * google-services.json is absent, [isAvailable] is false and sharing is
 * disabled in the UI while everything else works offline from Room.
 */
@Singleton
class LedgerSyncService @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    val isAvailable: Boolean
        get() = FirebaseApp.getApps(context).isNotEmpty()

    private val firestore: FirebaseFirestore
        get() = FirebaseFirestore.getInstance()

    private val auth: FirebaseAuth
        get() = FirebaseAuth.getInstance()

    /** Signs in anonymously if needed and returns the uid. */
    private suspend fun ensureSignedIn(): String {
        auth.currentUser?.let { return it.uid }
        val result = auth.signInAnonymously().await()
        return result.user?.uid ?: error("Anonymous sign-in returned no user")
    }

    fun newShareToken(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789"
        val random = SecureRandom()
        return buildString(TOKEN_LENGTH) {
            repeat(TOKEN_LENGTH) { append(alphabet[random.nextInt(alphabet.length)]) }
        }
    }

    /**
     * Writes (or rewrites) the full snapshot for a shared ledger. Called after
     * every local mutation touching a shared contact, so the web page is
     * always a live source of truth.
     */
    suspend fun publish(
        token: String,
        ownerName: String,
        contact: ContactEntity,
        transactions: List<TransactionEntity>,
        balanceMinor: Long,
        currencyCode: String,
    ) {
        val uid = ensureSignedIn()
        val doc = mapOf(
            "ownerUid" to uid,
            "ownerName" to ownerName,
            "contactName" to contact.name,
            "currencyCode" to currencyCode,
            "balanceMinor" to balanceMinor,
            "updatedAt" to System.currentTimeMillis(),
            "transactions" to transactions.map { tx ->
                mapOf(
                    "id" to tx.id,
                    "amountMinor" to tx.amountMinor,
                    "direction" to tx.direction.name,
                    "date" to tx.date,
                    "note" to tx.note,
                    "category" to tx.category?.label,
                )
            },
        )
        firestore.collection(LEDGERS).document(token).set(doc).await()
    }

    /** Deletes the ledger document so the old link stops resolving. */
    suspend fun revoke(token: String) {
        ensureSignedIn()
        firestore.collection(LEDGERS).document(token).delete().await()
    }

    fun shareUrl(token: String): String = "$SHARE_BASE_URL/ledger/$token"

    companion object {
        private const val TOKEN_LENGTH = 20
        private const val LEDGERS = "ledgers"

        /**
         * Replace with your Firebase Hosting domain (see web/README section in
         * the repo README). The hosting rewrite maps /ledger/** to the viewer
         * page, which reads the token from the path.
         */
        const val SHARE_BASE_URL = "https://squared-ledger.web.app"
    }
}
