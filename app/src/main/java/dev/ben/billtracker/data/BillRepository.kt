package dev.ben.billtracker.data

import dev.ben.billtracker.domain.BillingCycle
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** Single source of truth between the database and the UI. */
class BillRepository(private val dao: BillDao) {

    val bills: Flow<List<Bill>> = dao.observeAll()

    suspend fun getById(id: Long): Bill? = dao.getById(id)

    /** Insert when id == 0, otherwise update. */
    suspend fun addOrUpdate(bill: Bill) {
        if (bill.id == 0L) dao.insert(bill) else dao.update(bill)
    }

    suspend fun delete(bill: Bill) = dao.delete(bill)

    suspend fun setPaid(id: Long, paid: Boolean) = dao.setPaid(id, paid)

    /**
     * Resets any bill belonging to an older cycle. Safe to call on every app
     * launch and from the background worker — it only acts when actually needed.
     */
    suspend fun applyCycleResetIfNeeded(today: LocalDate = LocalDate.now()) {
        dao.resetForCycle(BillingCycle.cycleStart(today).toEpochDay())
    }

    /** Manual/testing reset: force everything unpaid for the current cycle. */
    suspend fun forceReset(today: LocalDate = LocalDate.now()) {
        dao.forceResetAll(BillingCycle.cycleStart(today).toEpochDay())
    }
}
