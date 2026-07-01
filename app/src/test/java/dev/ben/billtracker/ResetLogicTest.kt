package dev.ben.billtracker

import dev.ben.billtracker.data.Bill
import dev.ben.billtracker.domain.ResetLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ResetLogicTest {

    private fun bill(name: String, paid: Boolean, lastReset: LocalDate) = Bill(
        id = 0L, name = name, amount = 50.0, dueDay = 1,
        isActive = true, isPaid = paid,
        createdDate = lastReset, lastResetDate = lastReset
    )

    @Test
    fun `all bills return to unpaid after 25 April as per the spec example`() {
        val marchCycleStart = LocalDate.of(2026, 3, 25)
        val bills = listOf(
            bill("Rent", paid = true, lastReset = marchCycleStart),
            bill("Phone", paid = false, lastReset = marchCycleStart),
            bill("Electric", paid = true, lastReset = marchCycleStart)
        )

        // It's now the 26th of April -> a new cycle has begun.
        val today = LocalDate.of(2026, 4, 26)
        val result = ResetLogic.resetForNewCycle(bills, today)

        assertTrue(result.all { !it.isPaid })
        assertTrue(result.all { it.lastResetDate == LocalDate.of(2026, 4, 25) })
    }

    @Test
    fun `bills already reset for the current cycle are left untouched`() {
        val today = LocalDate.of(2026, 3, 27)
        val cycleStart = LocalDate.of(2026, 3, 25)
        val bills = listOf(bill("Rent", paid = true, lastReset = cycleStart))

        val result = ResetLogic.resetForNewCycle(bills, today)

        // Still paid — a within-cycle "paid" tap must never be wiped by the reset check.
        assertTrue(result.single().isPaid)
        assertEquals(cycleStart, result.single().lastResetDate)
    }

    @Test
    fun `reset collapses multiple missed cycles into one`() {
        // Phone off since January; reopened in June.
        val bills = listOf(bill("Rent", paid = true, lastReset = LocalDate.of(2026, 1, 25)))
        val today = LocalDate.of(2026, 6, 3)

        val result = ResetLogic.resetForNewCycle(bills, today)

        assertFalse(result.single().isPaid)
        assertEquals(LocalDate.of(2026, 5, 25), result.single().lastResetDate)
    }

    @Test
    fun `newly added bill mid-cycle is not immediately reset`() {
        val today = LocalDate.of(2026, 3, 27)
        val cycleStart = LocalDate.of(2026, 3, 25)
        val freshBill = bill("New subscription", paid = false, lastReset = cycleStart)

        val result = ResetLogic.resetForNewCycle(listOf(freshBill), today)

        assertEquals(freshBill, result.single())
    }
}
