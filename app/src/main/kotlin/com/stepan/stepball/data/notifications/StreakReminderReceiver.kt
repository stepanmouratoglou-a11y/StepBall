package com.stepan.stepball.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class StreakReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val manager = StreakReminderManager(context.applicationContext)
        when (intent?.action) {
            StreakReminderManager.ACTION_DAILY_STREAK_REMINDER -> {
                manager.onAlarmTriggered()
            }
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                manager.rescheduleIfEnabled()
                BackgroundNotificationScheduler.ensureScheduled(context.applicationContext)
                if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
                    intent.action == Intent.ACTION_MY_PACKAGE_REPLACED
                ) {
                    BackgroundNotificationScheduler.triggerImmediateSync(context.applicationContext)
                }
            }
        }
    }
}
