package com.custom.datawidget.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

class DataWidgetSyncWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        // Trigger widget update. Network usage querying happens inside DataWidget.provideGlance
        DataWidget().updateAll(applicationContext)
        return Result.success()
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "DataWidgetSyncWork"

        /**
         * Schedules the 15-minute background sync. 
         * Uses ExistingPeriodicWorkPolicy.KEEP to prevent battery-draining duplicate scheduling.
         */
        fun schedule(context: Context) {
            val workRequest = PeriodicWorkRequestBuilder<DataWidgetSyncWorker>(
                15, TimeUnit.MINUTES // Minimum background interval allowed by Android
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
        }
    }
}
