package dev.ben.billtracker.domain

import java.time.LocalDate

/**
 * Pure, side-effect-free billing-cycle maths.
 *
 * The billing "month" is NOT a calendar month. Each cycle runs from the 25th of
 * one month to the 25th of the next, e.g. 25 Jan -> 25 Feb is one period.
 *
 * The 25th is a safe boundary for every month (all months have at least 25 days),
 * so there are no February / leap-year edge cases for the boundary date itself.
 */
object BillingCycle {

    /** Day of month on which every new cycle starts (and the previous one ends). */
    const val RESET_DAY = 25

    /**
     * Start date (inclusive) of the billing cycle that [today] falls into.
     *
     *  - On or after the 25th -> cycle started on the 25th of THIS month.
     *  - Before the 25th      -> cycle started on the 25th of the PREVIOUS month.
     */
    fun cycleStart(today: LocalDate): LocalDate =
        if (today.dayOfMonth >= RESET_DAY) {
            today.withDayOfMonth(RESET_DAY)
        } else {
            today.minusMonths(1).withDayOfMonth(RESET_DAY)
        }

    /** End date of the current cycle == start of the next cycle (exclusive bound). */
    fun cycleEnd(today: LocalDate): LocalDate = cycleStart(today).plusMonths(1)

    /**
     * True if a reset is required: the cycle a bill was last reset for is older
     * than the cycle [today] belongs to. Any number of missed cycles collapse
     * into a single reset (correct behaviour if the app is unopened for months).
     */
    fun isResetRequired(lastResetCycleStart: LocalDate?, today: LocalDate): Boolean =
        lastResetCycleStart == null || lastResetCycleStart.isBefore(cycleStart(today))
}
