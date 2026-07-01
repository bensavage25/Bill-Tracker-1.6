package dev.ben.billtracker.domain

import dev.ben.billtracker.data.Bill

/**
 * Pure money maths for a cycle. Only ACTIVE bills count toward totals; inactive
 * bills are hidden from the home screen and excluded from every total.
 */
object BillMath {

    fun total(bills: List<Bill>): Double =
        bills.filter { it.isActive }.sumOf { it.amount }

    fun paid(bills: List<Bill>): Double =
        bills.filter { it.isActive && it.isPaid }.sumOf { it.amount }

    /** Remaining = total active bills - paid active bills. */
    fun remaining(bills: List<Bill>): Double = total(bills) - paid(bills)
}
