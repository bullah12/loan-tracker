package com.squared.ledger.data.local

import androidx.room.TypeConverter
import com.squared.ledger.data.model.Category
import com.squared.ledger.data.model.TransactionDirection

class Converters {
    @TypeConverter
    fun directionToString(value: TransactionDirection): String = value.name

    @TypeConverter
    fun stringToDirection(value: String): TransactionDirection =
        TransactionDirection.valueOf(value)

    @TypeConverter
    fun categoryToString(value: Category?): String? = value?.name

    @TypeConverter
    fun stringToCategory(value: String?): Category? =
        value?.let { runCatching { Category.valueOf(it) }.getOrNull() }
}
