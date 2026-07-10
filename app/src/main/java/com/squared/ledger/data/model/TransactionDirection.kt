package com.squared.ledger.data.model

/**
 * Every transaction is stored with a positive amount plus one of these
 * directions. The signed contribution to a contact's net balance
 * (positive = they owe me) is `amount * sign`.
 */
enum class TransactionDirection(val sign: Int) {
    /** I lent them money — their debt to me goes up. */
    I_LENT(+1),

    /** I borrowed from them — my debt to them goes up. */
    I_BORROWED(-1),

    /** They paid me back — their debt to me goes down. */
    THEY_REPAID_ME(-1),

    /** I paid them back — my debt to them goes down. */
    I_REPAID_THEM(+1);

    val isRepayment: Boolean
        get() = this == THEY_REPAID_ME || this == I_REPAID_THEM
}
