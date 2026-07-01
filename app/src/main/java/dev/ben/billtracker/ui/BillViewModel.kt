package dev.ben.billtracker.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.ben.billtracker.data.Bill
import dev.ben.billtracker.data.BillDatabase
import dev.ben.billtracker.data.BillRepository
import dev.ben.billtracker.domain.BillMath
import dev.ben.billtracker.domain.BillingCycle
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Everything the home screen needs, derived from the current list of bills. */
data class HomeUiState(
    val bills: List<Bill> = emptyList(),
    val cycleStart: LocalDate = BillingCycle.cycleStart(LocalDate.now()),
    val cycleEnd: LocalDate = BillingCycle.cycleEnd(LocalDate.now()),
    val total: Double = 0.0,
    val paid: Double = 0.0,
    val remaining: Double = 0.0
)

class BillViewModel(app: Application) : AndroidViewModel(app) {

    private val repo: BillRepository =
        BillRepository(BillDatabase.getInstance(app).billDao())

    init {
        // Primary reset mechanism: detect a new cycle whenever the app is opened.
        viewModelScope.launch { repo.applyCycleResetIfNeeded() }
    }

    /** Home-screen state: active bills only, with live totals. */
    val uiState: StateFlow<HomeUiState> = repo.bills
        .map { all ->
            val today = LocalDate.now()
            HomeUiState(
                bills = all.filter { it.isActive },
                cycleStart = BillingCycle.cycleStart(today),
                cycleEnd = BillingCycle.cycleEnd(today),
                total = BillMath.total(all),
                paid = BillMath.paid(all),
                remaining = BillMath.remaining(all)
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    /** All bills (active + inactive) for the manage screen. */
    val allBills: StateFlow<List<Bill>> = repo.bills
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun togglePaid(bill: Bill) = viewModelScope.launch {
        repo.setPaid(bill.id, !bill.isPaid)
    }

    fun saveBill(bill: Bill) = viewModelScope.launch { repo.addOrUpdate(bill) }

    fun deleteBill(bill: Bill) = viewModelScope.launch { repo.delete(bill) }

    suspend fun loadBill(id: Long): Bill? = repo.getById(id)

    /** Manual reset from the settings screen (for testing the cycle behaviour). */
    fun manualReset() = viewModelScope.launch { repo.forceReset() }

    /** Cycle dates for the settings screen. */
    fun currentCycle(): Pair<LocalDate, LocalDate> {
        val today = LocalDate.now()
        return BillingCycle.cycleStart(today) to BillingCycle.cycleEnd(today)
    }
}
