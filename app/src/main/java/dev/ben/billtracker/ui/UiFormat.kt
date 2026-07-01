package dev.ben.billtracker.ui

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Shared display helpers for dates and day-of-month ordinals. */
object UiFormat {

    private val dateFmt: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d MMM yyyy", Locale.UK)

    fun date(d: LocalDate): String = d.format(dateFmt)

    /** 1 -> "1st", 2 -> "2nd", 3 -> "3rd", 21 -> "21st", etc. */
    fun ordinal(day: Int): String {
        val suffix = when {
            day in 11..13 -> "th"
            day % 10 == 1 -> "st"
            day % 10 == 2 -> "nd"
            day % 10 == 3 -> "rd"
            else -> "th"
        }
        return "$day$suffix"
    }
}
