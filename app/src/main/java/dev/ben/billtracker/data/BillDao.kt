package dev.ben.billtracker.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BillDao {

    /** All bills, ordered by due day then name. Emits again on every change. */
    @Query("SELECT * FROM bills ORDER BY dueDay ASC, name ASC")
    fun observeAll(): Flow<List<Bill>>

    @Query("SELECT * FROM bills WHERE id = :id")
    suspend fun getById(id: Long): Bill?

    @Insert
    suspend fun insert(bill: Bill): Long

    @Update
    suspend fun update(bill: Bill)

    @Delete
    suspend fun delete(bill: Bill)

    @Query("UPDATE bills SET isPaid = :paid WHERE id = :id")
    suspend fun setPaid(id: Long, paid: Boolean)

    /**
     * Cycle reset: any bill last reset for an OLDER cycle is marked unpaid and
     * stamped with the new cycle start. Idempotent — running it repeatedly in the
     * same cycle changes nothing. (Booleans are stored as 0/1 by Room.)
     */
    @Query(
        "UPDATE bills SET isPaid = 0, lastResetDate = :cycleStartEpochDay " +
        "WHERE lastResetDate < :cycleStartEpochDay"
    )
    suspend fun resetForCycle(cycleStartEpochDay: Long)

    /** Force every bill unpaid for the current cycle (manual test reset). */
    @Query("UPDATE bills SET isPaid = 0, lastResetDate = :cycleStartEpochDay")
    suspend fun forceResetAll(cycleStartEpochDay: Long)
}
