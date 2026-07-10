package com.squared.ledger

import com.squared.ledger.data.local.entity.TransactionEntity
import com.squared.ledger.data.model.TransactionDirection
import org.junit.Assert.assertEquals
import org.junit.Test

class BalanceMathTest {

    private fun tx(amountMinor: Long, direction: TransactionDirection) =
        TransactionEntity(
            contactId = "c1",
            amountMinor = amountMinor,
            direction = direction,
            date = 0L,
        )

    @Test
    fun `lending increases what they owe me`() {
        assertEquals(5000L, tx(5000, TransactionDirection.I_LENT).signedAmountMinor)
    }

    @Test
    fun `borrowing decreases the balance`() {
        assertEquals(-3000L, tx(3000, TransactionDirection.I_BORROWED).signedAmountMinor)
    }

    @Test
    fun `their repayment cancels my loan exactly`() {
        val balance = tx(5000, TransactionDirection.I_LENT).signedAmountMinor +
            tx(5000, TransactionDirection.THEY_REPAID_ME).signedAmountMinor
        assertEquals(0L, balance)
    }

    @Test
    fun `my repayment cancels my borrowing exactly`() {
        val balance = tx(3000, TransactionDirection.I_BORROWED).signedAmountMinor +
            tx(3000, TransactionDirection.I_REPAID_THEM).signedAmountMinor
        assertEquals(0L, balance)
    }

    @Test
    fun `mixed history nets correctly`() {
        // I lent 50, they repaid 20, I borrowed 10 => they owe me 20.
        val balance = listOf(
            tx(5000, TransactionDirection.I_LENT),
            tx(2000, TransactionDirection.THEY_REPAID_ME),
            tx(1000, TransactionDirection.I_BORROWED),
        ).sumOf { it.signedAmountMinor }
        assertEquals(2000L, balance)
    }
}
