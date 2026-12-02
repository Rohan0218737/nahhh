package com.breasy.prank

import android.content.Context
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.roundToLong

object BalanceStore {
    private const val PREFS_NAME = "breasy_prank_prefs_v5"
    private const val KEY_CENTS = "balance_cents"
    private const val DEFAULT_CENTS = 10L // 0,10 € iniziale

    fun getCents(context: Context): Long {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY_CENTS)) {
            prefs.edit().putLong(KEY_CENTS, DEFAULT_CENTS).apply()
            return DEFAULT_CENTS
        }
        return prefs.getLong(KEY_CENTS, DEFAULT_CENTS).coerceAtLeast(0L)
    }

    fun setCents(context: Context, cents: Long) {
        val safe = cents.coerceIn(0L, 999999999L)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_CENTS, safe)
            .apply()
    }

    fun parseToCents(raw: String): Long? {
        val cleaned = raw
            .replace("€", "")
            .replace(" ", "")
            .replace(",", ".")
            .trim()
        if (cleaned.isEmpty()) return null
        val value = cleaned.toDoubleOrNull() ?: return null
        if (value.isNaN() || value.isInfinite() || value < 0.0) return null
        return (value * 100.0).roundToLong().coerceIn(0L, 999999999L)
    }

    fun formatCents(cents: Long): String {
        val safe = cents.coerceAtLeast(0L)
        val amount = safe / 100.0
        val symbols = DecimalFormatSymbols(Locale.ITALY)
        val formatter = DecimalFormat("#,##0.00", symbols)
        return "${formatter.format(amount)} €"
    }
}
