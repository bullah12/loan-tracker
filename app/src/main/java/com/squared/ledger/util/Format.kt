package com.squared.ledger.util

import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.abs

object Format {

    /** "$12.50" style, device-locale currency, from minor units. */
    fun money(minor: Long): String =
        NumberFormat.getCurrencyInstance().format(minor / 100.0)

    /** Like [money] but always on the absolute value ("owes you $12.50"). */
    fun moneyAbs(minor: Long): String = money(abs(minor))

    /** Signed amount for feeds/detail: "+$50.00" / "-$18.50" / "$0.00". */
    fun signedMoney(minor: Long): String {
        val prefix = when {
            minor > 0 -> "+"
            minor < 0 -> "-"
            else -> ""
        }
        return prefix + moneyAbs(minor)
    }

    /**
     * Parses free-typed amount input ("12", "12.5", "12.50") into minor
     * units, or null if not a valid positive amount.
     */
    fun parseToMinor(input: String): Long? {
        val cleaned = input.trim().replace(",", ".")
        if (cleaned.isEmpty()) return null
        val parts = cleaned.split(".")
        if (parts.size > 2) return null
        val whole = parts[0].ifEmpty { "0" }.toLongOrNull() ?: return null
        val fractionRaw = parts.getOrNull(1) ?: ""
        if (fractionRaw.length > 2 || fractionRaw.any { !it.isDigit() }) return null
        val fraction = fractionRaw.padEnd(2, '0').ifEmpty { "00" }.toLong()
        val minor = whole * 100 + fraction
        return if (minor > 0) minor else null
    }

    private val dayFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy")
    private val shortDayFormatter = DateTimeFormatter.ofPattern("MMM d")

    fun date(epochMillis: Long): String = toLocalDate(epochMillis).format(dayFormatter)

    /** Compact relative-ish date for list rows: "Today", "Yesterday", "Mar 4". */
    fun dateShort(epochMillis: Long): String {
        val date = toLocalDate(epochMillis)
        val today = LocalDate.now()
        return when (date) {
            today -> "Today"
            today.minusDays(1) -> "Yesterday"
            else -> date.format(shortDayFormatter)
        }
    }

    /** Day-group header for the Activity feed: "Today, Jul 14" / "Jul 11". */
    fun dateHeader(epochMillis: Long): String {
        val date = toLocalDate(epochMillis)
        val today = LocalDate.now()
        val label = date.format(shortDayFormatter)
        return when (date) {
            today -> "Today, $label"
            today.minusDays(1) -> "Yesterday, $label"
            else -> label
        }
    }

    fun toLocalDate(epochMillis: Long): LocalDate =
        Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDate()

    fun fromLocalDate(date: LocalDate): Long =
        date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
}
