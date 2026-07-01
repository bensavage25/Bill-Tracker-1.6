package dev.ben.billtracker.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dev.ben.billtracker.data.BillDatabase
import dev.ben.billtracker.data.BillRepository

/**
 * Background check that performs the cycle reset even if the user hasn't opened
 * the app. Scheduled once a day; WorkManager persists the schedule across reboots,
 * so a powered-off phone still resets correctly once it's back on.
 *
 * The reset is idempotent, so running daily is harmless — it only acts on the 25th
 * (or the first run after a missed 25th).
 */
class ResetWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = try {
        val dao = BillDatabase.getInstance(applicationContext).billDao()
        BillRepository(dao).applyCycleResetIfNeeded()
        Result.success()
    } catch (t: Throwable) {
        // Transient DB/IO issue — let WorkManager retry with back-off.
        Result.retry()
    }
}
