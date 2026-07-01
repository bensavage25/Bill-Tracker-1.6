package dev.ben.billtracker

import dev.ben.billtracker.domain.BillingCycle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class BillingCycleTest {

    @Test
    fun `cycle start when today is on the 25th`() {
        val today = LocalDate.of(2026, 3, 25)
        assertEquals(LocalDate.of(2026, 3, 25), BillingCycle.cycleStart(today))
    }

    @Test
    fun `cycle start when today is after the 25th`() {
        val today = LocalDate.of(2026, 3, 30)
        assertEquals(LocalDate.of(2026, 3, 25), BillingCycle.cycleStart(today))
    }

    @Test
    fun `cycle start when today is before the 25th rolls back to previous month`() {
        val today = LocalDate.of(2026, 4, 10)
        assertEquals(LocalDate.of(2026, 3, 25), BillingCycle.cycleStart(today))
    }

    @Test
    fun `25 March to 25 April is one full cycle`() {
        val today = LocalDate.of(2026, 4, 1) // squarely inside the cycle
        assertEquals(LocalDate.of(2026, 3, 25), BillingCycle.cycleStart(today))
        assertEquals(LocalDate.of(2026, 4, 25), BillingCycle.cycleEnd(today))
    }

    @Test
    fun `cycle spanning a year boundary`() {
        val today = LocalDate.of(2026, 1, 10)
        assertEquals(LocalDate.of(2025, 12, 25), BillingCycle.cycleStart(today))
        assertEquals(LocalDate.of(2026, 1, 25), BillingCycle.cycleEnd(today))
    }

    @Test
    fun `February in a non-leap year`() {
        val today = LocalDate.of(2027, 2, 20) // 2027 is not a leap year
        assertEquals(LocalDate.of(2027, 1, 25), BillingCycle.cycleStart(today))
        assertEquals(LocalDate.of(2027, 2, 25), BillingCycle.cycleEnd(today))
    }

    @Test
    fun `February in a leap year`() {
        val today = LocalDate.of(2028, 2, 29) // 2028 is a leap year
        assertEquals(LocalDate.of(2028, 1, 25), BillingCycle.cycleStart(today))
        assertEquals(LocalDate.of(2028, 2, 25), BillingCycle.cycleEnd(today))
    }

    @Test
    fun `reset required when last reset was for an older cycle`() {
        val lastReset = LocalDate.of(2026, 2, 25)
        val today = LocalDate.of(2026, 3, 26)
        assertTrue(BillingCycle.isResetRequired(lastReset, today))
    }

    @Test
    fun `reset not required when already reset for the current cycle`() {
        val lastReset = LocalDate.of(2026, 3, 25)
        val today = LocalDate.of(2026, 3, 30)
        assertFalse(BillingCycle.isResetRequired(lastReset, today))
    }

    @Test
    fun `reset required when there is no prior reset date`() {
        assertTrue(BillingCycle.isResetRequired(null, LocalDate.of(2026, 5, 1)))
    }

    @Test
    fun `reset required after phone was off for several months collapses to one reset`() {
        // App last reset back in January, phone off, user reopens in June.
        val lastReset = LocalDate.of(2026, 1, 25)
        val today = LocalDate.of(2026, 6, 3)
        assertTrue(BillingCycle.isResetRequired(lastReset, today))
        assertEquals(LocalDate.of(2026, 5, 25), BillingCycle.cycleStart(today))
    }
}
