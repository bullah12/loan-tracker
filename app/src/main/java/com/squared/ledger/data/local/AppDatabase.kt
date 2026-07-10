package com.squared.ledger.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.squared.ledger.data.local.dao.ContactDao
import com.squared.ledger.data.local.dao.TransactionDao
import com.squared.ledger.data.local.entity.ContactEntity
import com.squared.ledger.data.local.entity.TransactionEntity

@Database(
    entities = [ContactEntity::class, TransactionEntity::class],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun contactDao(): ContactDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        const val NAME = "squared.db"
    }
}
