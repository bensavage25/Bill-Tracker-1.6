package dev.ben.billtracker.domain

import dev.ben.billtracker.data.Bill
import java.time.LocalDate

/**
 * Pure, testable mirror of the SQL reset performed in [dev.ben.billtracker.data.BillDao].
 *
 * A bill is reset (isPaid -> false, lastResetDate -> current cycle start) only if
 * it was last reset for an OLDER cycle. Bills already stamped with the current
 * cycle are left untouched, so paying/unpaying within a cycle is never disturbed
 * and freshly added bills are never wrongly wiped.
 *
 * NOTE: The DAO query and this function implement the same rule and must be kept
 * in sync. This version exists so the rule can be unit-tested without a database.
 */
object ResetLogic {

    fun resetForNewCycle(bills: List<Bill>, today: LocalDate): List<Bill> {
        val start = BillingCycle.cycleStart(today)
        return bills.map { bill ->
            if (bill.lastResetDate.isBefore(start)) {
                bill.copy(isPaid = false, lastResetDate = start)
            } else {
                bill
            }
        }
    }
}
