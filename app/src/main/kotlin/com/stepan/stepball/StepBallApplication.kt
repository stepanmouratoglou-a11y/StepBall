package com.stepan.stepball

import android.app.Application
import com.stepan.stepball.data.BackgroundNotificationScheduler
import com.stepan.stepball.data.StreakReminderManager

class StepBallApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Keep daily streak alarms and periodic background notification sync armed
        // whenever the app process starts (normal launch or background wake).
        StreakReminderManager(applicationContext).rescheduleIfEnabled()
        BackgroundNotificationScheduler.ensureScheduled(applicationContext)
    }
}
