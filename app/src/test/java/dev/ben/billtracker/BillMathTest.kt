package dev.ben.billtracker

import dev.ben.billtracker.data.Bill
import dev.ben.billtracker.domain.BillMath
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class BillMathTest {

    private val cycleStart = LocalDate.of(2026, 3, 25)

    private fun bill(name: String, amount: Double, paid: Boolean = false, active: Boolean = true) =
        Bill(
            id = 0L,
            name = name,
            amount = amount,
            dueDay = 1,
            isActive = active,
            isPaid = paid,
            createdDate = cycleStart,
            lastResetDate = cycleStart
        )

    @Test
    fun `total of Rent Phone Electric example`() {
        val bills = listOf(
            bill("Rent", 500.0),
            bill("Phone", 40.0),
            bill("Electric", 80.0)
        )
        assertEquals(620.0, BillMath.total(bills), 0.001)
    }

    @Test
    fun `remaining after paying Rent matches the spec example`() {
        val bills = listOf(
            bill("Rent", 500.0, paid = true),
            bill("Phone", 40.0),
            bill("Electric", 80.0)
        )
        assertEquals(620.0, BillMath.total(bills), 0.001)
        assertEquals(500.0, BillMath.paid(bills), 0.001)
        assertEquals(120.0, BillMath.remaining(bills), 0.001)
    }

    @Test
    fun `remaining is zero when everything is paid`() {
        val bills = listOf(bill("Rent", 500.0, paid = true), bill("Phone", 40.0, paid = true))
        assertEquals(0.0, BillMath.remaining(bills), 0.001)
    }

    @Test
    fun `inactive bills are excluded from every total`() {
        val bills = listOf(
            bill("Rent", 500.0),
            bill("Old gym membership", 30.0, active = false)
        )
        assertEquals(500.0, BillMath.total(bills), 0.001)
        assertEquals(500.0, BillMath.remaining(bills), 0.001)
    }

    @Test
    fun `empty bill list totals to zero`() {
        assertEquals(0.0, BillMath.total(emptyList()), 0.001)
        assertEquals(0.0, BillMath.paid(emptyList()), 0.001)
        assertEquals(0.0, BillMath.remaining(emptyList()), 0.001)
    }
}
