package com.tsrp.bank.utils

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Currency
import java.util.Date
import java.util.Locale

object Format {
    fun money(value: Double, currency: String = "USD", locale: Locale = Locale.getDefault()): String {
        return try {
            val nf = NumberFormat.getCurrencyInstance(locale)
            nf.currency = Currency.getInstance(currency)
            nf.maximumFractionDigits = 2
            nf.format(value)
        } catch (_: Throwable) {
            "$currency ${"%,.2f".format(value)}"
        }
    }

    fun masked(number: String): String = when {
        number.length <= 4 -> number
        else -> "•••• •••• •••• ${number.takeLast(4)}"
    }

    fun relativeTime(timestamp: Long, locale: Locale = Locale.getDefault()): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp
        return when {
            diff < 60_000 -> "just now"
            diff < 3_600_000 -> "${diff / 60_000} min ago"
            diff < 86_400_000 -> "${diff / 3_600_000} h ago"
            diff < 7 * 86_400_000 -> "${diff / 86_400_000} d ago"
            else -> SimpleDateFormat("dd MMM yyyy", locale).format(Date(timestamp))
        }
    }

    fun fullDate(timestamp: Long, locale: Locale = Locale.getDefault()): String =
        SimpleDateFormat("dd MMM yyyy • HH:mm", locale).format(Date(timestamp))
}