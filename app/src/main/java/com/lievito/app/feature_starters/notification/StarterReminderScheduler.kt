package com.lievito.app.feature_starters.notification

import android.content.Context
import androidx.work.*
import java.util.Calendar
import java.util.concurrent.TimeUnit

fun scheduleStarterReminder(
    context: Context,
    starterId: String,
    starterName: String,
    reminderDays: Set<String>,
    hour: Int,
    minute: Int
) {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        if (before(now)) add(Calendar.DAY_OF_MONTH, 1)
    }

    val delay = target.timeInMillis - now.timeInMillis

    val data = workDataOf(
        "starterId" to starterId,
        "starterName" to starterName,
        "reminderDays" to reminderDays.toTypedArray()
    )

    val request = PeriodicWorkRequestBuilder<StarterReminderWorker>(1, TimeUnit.DAYS)
        .setInitialDelay(delay, TimeUnit.MILLISECONDS)
        .setInputData(data)
        .build()

    WorkManager.getInstance(context)
        .enqueueUniquePeriodicWork(
            "starter_reminder_$starterId",
            ExistingPeriodicWorkPolicy.REPLACE,
            request
        )
}