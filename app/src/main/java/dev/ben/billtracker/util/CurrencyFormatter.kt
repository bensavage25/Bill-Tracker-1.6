package dev.ben.billtracker.util

import java.text.NumberFormat
import java.util.Locale

/** UK currency formatting: 1250.5 -> "£1,250.50". */
object CurrencyFormatter {
    private val uk: NumberFormat = NumberFormat.getCurrencyInstance(Locale.UK)
    fun format(amount: Double): String = uk.format(amount)
}
