package com.stepan.stepball.data

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/**
 * Schedules reliable WorkManager background sync so notifications are delivered even when
 * the app is closed or after the phone restarts.
 */
object BackgroundNotificationScheduler {
    private const val PERIODIC_WORK_NAME = "stepball_bg_notification_sync"
    private const val IMMEDIATE_WORK_NAME = "stepball_bg_notification_sync_now"
    private const val SYNC_INTERVAL_MINUTES = 15L

    private fun networkConstraints(): Constraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    fun ensureScheduled(context: Context) {
        val request = PeriodicWorkRequestBuilder<BackgroundNotificationWorker>(
            SYNC_INTERVAL_MINUTES,
            TimeUnit.MINUTES
        )
            .setConstraints(networkConstraints())
            .build()

        runCatching {
            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }

    fun triggerImmediateSync(context: Context) {
        val request = OneTimeWorkRequestBuilder<BackgroundNotificationWorker>()
            .setConstraints(networkConstraints())
            .build()

        runCatching {
            WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
                IMMEDIATE_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}
