package dev.ben.billtracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/**
 * A single recurring monthly bill.
 *
 * @property amount        GBP amount in pounds (e.g. 85.00). Stored as a Double;
 *                         fine for the handful of bills a personal budget holds.
 * @property dueDay        Day of the month the bill is due (1..31).
 * @property isActive      Inactive bills are hidden from the home screen and
 *                         excluded from all totals, but kept for later.
 * @property isPaid        Paid status for the CURRENT billing cycle.
 * @property lastResetDate The start date of the cycle this bill was last reset
 *                         for. Drives the automatic monthly reset.
 */
@Entity(tableName = "bills")
data class Bill(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val amount: Double,
    val dueDay: Int,
    val notes: String = "",
    val isActive: Boolean = true,
    val isPaid: Boolean = false,
    val createdDate: LocalDate = LocalDate.now(),
    val lastResetDate: LocalDate = LocalDate.now()
)
