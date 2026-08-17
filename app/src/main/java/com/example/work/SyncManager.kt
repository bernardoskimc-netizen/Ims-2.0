package com.example.work

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

/**
 * SyncManager encapsulates scheduling and tracking background synchronization tasks
 * via Android Jetpack WorkManager.
 */
object SyncManager {

    const val PERIODIC_SYNC_WORK_NAME = "PrintOpsPeriodicDataSync"
    const val ONE_TIME_SYNC_WORK_NAME = "PrintOpsImmediateDataSync"

    /**
     * Constraints requiring an active internet connection to execute sync.
     * When the device is offline, WorkManager automatically holds the task
     * and triggers execution as soon as connectivity is restored.
     */
    private val syncConstraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .setRequiresBatteryNotLow(false)
        .build()

    /**
     * Schedules a recurring periodic sync task (minimum interval is 15 minutes per Android OS limits).
     */
    fun schedulePeriodicSync(context: Context, repeatIntervalMinutes: Long = 15) {
        val periodicRequest = PeriodicWorkRequestBuilder<SyncWorker>(
            repeatIntervalMinutes,
            TimeUnit.MINUTES,
            5,
            TimeUnit.MINUTES // 5-minute flex interval
        )
            .setConstraints(syncConstraints)
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                15,
                TimeUnit.SECONDS
            )
            .addTag("periodic_sync")
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIODIC_SYNC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            periodicRequest
        )
    }

    /**
     * Triggers an immediate one-time sync task as soon as network is available.
     */
    fun triggerImmediateSync(context: Context) {
        val oneTimeRequest = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(syncConstraints)
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                10,
                TimeUnit.SECONDS
            )
            .addTag("immediate_sync")
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            ONE_TIME_SYNC_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            oneTimeRequest
        )
    }

    /**
     * Observes the status of the immediate or periodic sync work as a Kotlin Flow.
     */
    fun getSyncWorkInfoFlow(context: Context): Flow<WorkInfo?> {
        return WorkManager.getInstance(context)
            .getWorkInfosForUniqueWorkFlow(ONE_TIME_SYNC_WORK_NAME)
            .map { list -> list.firstOrNull() }
    }

    /**
     * Cancels all scheduled synchronization tasks.
     */
    fun cancelAllSync(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(PERIODIC_SYNC_WORK_NAME)
        WorkManager.getInstance(context).cancelUniqueWork(ONE_TIME_SYNC_WORK_NAME)
    }
}
