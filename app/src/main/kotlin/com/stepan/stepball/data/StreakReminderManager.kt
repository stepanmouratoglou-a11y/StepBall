package com.stepan.stepball.data

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.stepan.stepball.MainActivity
import com.stepan.stepball.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class StreakReminderSettings(
    val enabled: Boolean = false,
    val hour: Int = 20,
    val minute: Int = 0
) {
    fun formattedTime(is24Hour: Boolean): String {
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)
        val localTime = LocalTime.of(safeHour, safeMinute)
        val pattern = if (is24Hour) "HH:mm" else "h:mm a"
        return localTime.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
    }
}

class StreakReminderManager(private val context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<StreakReminderSettings> = _settings.asStateFlow()

    init {
        ensureNotificationChannel()
    }

    private fun loadSettings(): StreakReminderSettings = StreakReminderSettings(
        enabled = prefs.getBoolean(KEY_ENABLED, false),
        hour = prefs.getInt(KEY_HOUR, DEFAULT_HOUR).coerceIn(0, 23),
        minute = prefs.getInt(KEY_MINUTE, DEFAULT_MINUTE).coerceIn(0, 59)
    )

    fun setEnabled(enabled: Boolean) {
        val current = loadSettings()
        val updated = current.copy(enabled = enabled)
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
        _settings.value = updated
        if (enabled) {
            scheduleNextReminder(updated.hour, updated.minute)
        } else {
            cancelScheduledReminder()
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)
        val current = loadSettings()
        val updated = current.copy(hour = safeHour, minute = safeMinute)
        prefs.edit()
            .putInt(KEY_HOUR, safeHour)
            .putInt(KEY_MINUTE, safeMinute)
            .apply()
        _settings.value = updated
        if (updated.enabled) {
            scheduleNextReminder(safeHour, safeMinute)
        }
    }

    fun updateStreakSnapshot(streakDays: Int, lastPlayedDate: String) {
        prefs.edit()
            .putInt(KEY_STREAK_DAYS, streakDays.coerceAtLeast(0))
            .putString(KEY_LAST_PLAYED_DATE, lastPlayedDate)
            .apply()
    }

    fun rescheduleIfEnabled() {
        val current = loadSettings()
        _settings.value = current
        if (current.enabled) {
            scheduleNextReminder(current.hour, current.minute)
        }
    }

    fun scheduleNextReminder(
        hour: Int = loadSettings().hour,
        minute: Int = loadSettings().minute,
        forceTomorrow: Boolean = false
    ) {
        val now = ZonedDateTime.now(ZoneId.systemDefault())
        val triggerAtMillis = computeNextTriggerMillis(
            hour = hour,
            minute = minute,
            now = now,
            forceNextDay = forceTomorrow
        )
        val pendingIntent = buildAlarmPendingIntent()
        alarmManager.cancel(pendingIntent)

        val canUseExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            alarmManager.canScheduleExactAlarms()

        runCatching {
            if (canUseExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        }.onFailure { err ->
            Log.w(TAG, "Falling back to inexact streak reminder alarm", err)
            runCatching {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        }
    }

    fun cancelScheduledReminder() {
        alarmManager.cancel(buildAlarmPendingIntent())
    }

    /**
     * Called by [StreakReminderReceiver] when the scheduled daily alarm triggers.
     * Posts a streak notification unless the user already played today, then schedules tomorrow's alarm.
     */
    fun onAlarmTriggered() {
        val current = loadSettings()
        if (!current.enabled) return

        val lastPlayedDate = prefs.getString(KEY_LAST_PLAYED_DATE, "").orEmpty()
        val streakDays = prefs.getInt(KEY_STREAK_DAYS, 0)
        val today = LocalDate.now()

        if (!hasPlayedToday(lastPlayedDate, today)) {
            postStreakNotification(streakDays)
        }

        // Schedule the next daily reminder for tomorrow at the user's chosen time
        scheduleNextReminder(
            hour = current.hour,
            minute = current.minute,
            forceTomorrow = true
        )
    }

    private fun postStreakNotification(streakDays: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        ensureNotificationChannel()

        val openHomeIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(FriendRequestNotifier.EXTRA_OPEN_TAB, TAB_HOME)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            openHomeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val (title, body) = if (streakDays > 0) {
            "Don't lose your $streakDays-day streak!" to
                "Play a quick QuizBall match today to keep your ${streakDays}d streak alive."
        } else {
            "Time for your daily QuizBall!" to
                "Jump in for a quick match today and start a new streak."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_tiki_taka)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }
    }

    private fun ensureNotificationChannel() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Daily Streak Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Daily reminder notifications to help you protect your QuizBall streak"
            enableVibration(true)
            enableLights(true)
        }
        manager.createNotificationChannel(channel)
    }

    private fun buildAlarmPendingIntent(): PendingIntent {
        val intent = Intent(context, StreakReminderReceiver::class.java).apply {
            action = ACTION_DAILY_STREAK_REMINDER
        }
        return PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        private const val TAG = "StreakReminderManager"
        private const val PREFS_NAME = "stepball_streak_reminder"
        private const val KEY_ENABLED = "reminder_enabled"
        private const val KEY_HOUR = "reminder_hour"
        private const val KEY_MINUTE = "reminder_minute"
        private const val KEY_STREAK_DAYS = "cached_streak_days"
        private const val KEY_LAST_PLAYED_DATE = "cached_last_played_date"
        private const val DEFAULT_HOUR = 20
        private const val DEFAULT_MINUTE = 0
        private const val CHANNEL_ID = "streak_reminders"
        private const val ALARM_REQUEST_CODE = 4401
        private const val NOTIFICATION_ID = 4402
        private const val TAB_HOME = 0

        const val ACTION_DAILY_STREAK_REMINDER = "com.stepan.stepball.ACTION_DAILY_STREAK_REMINDER"

        /**
         * Computes the next epoch millisecond when the daily reminder at [hour]:[minute]
         * should fire relative to [now]. If the time has already passed today (or [forceNextDay]
         * is true), schedules for tomorrow at [hour]:[minute].
         */
        fun computeNextTriggerMillis(
            hour: Int,
            minute: Int,
            now: ZonedDateTime,
            forceNextDay: Boolean = false
        ): Long {
            val safeHour = hour.coerceIn(0, 23)
            val safeMinute = minute.coerceIn(0, 59)
            var candidate = now
                .withHour(safeHour)
                .withMinute(safeMinute)
                .withSecond(0)
                .withNano(0)
            if (forceNextDay || !candidate.isAfter(now)) {
                candidate = candidate.plusDays(1)
            }
            return candidate.toInstant().toEpochMilli()
        }

        fun hasPlayedToday(lastPlayedDate: String, today: LocalDate): Boolean {
            if (lastPlayedDate.isBlank()) return false
            val parsed = runCatching { LocalDate.parse(lastPlayedDate.trim()) }.getOrNull()
            return parsed != null && parsed == today
        }
    }
}
