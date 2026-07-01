package dev.ben.billtracker

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dev.ben.billtracker.work.ResetWorker
import java.util.concurrent.TimeUnit

class BillTrackerApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        scheduleDailyResetCheck()
    }

    /**
     * Enqueue a once-a-day background reset check. KEEP means an existing schedule
     * survives app restarts without being duplicated. This is the safety net; the
     * app also checks on every launch (see BillViewModel), which covers the common
     * case of simply opening the app after the 25th.
     */
    private fun scheduleDailyResetCheck() {
        val request = PeriodicWorkRequestBuilder<ResetWorker>(1, TimeUnit.DAYS).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "daily_cycle_reset",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
