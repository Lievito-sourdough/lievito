package com.lievito.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class needed by hilt to generate the dependency graph
 * Application object lives for the entire duration of the app process
 */
@HiltAndroidApp
class LievitoApplication : Application() {
    // App wide initialization, analytics, crash reporting etc.
    // Library setup
    // Single ton dependencies

    override fun onCreate(){
        super.onCreate()
        createNotificationChannel()
    }

    private fun createNotificationChannel(){
        val starterChannel = NotificationChannel(
            "starter_reminder",
            "Starter Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        val fcmChannel = NotificationChannel(
            getString(R.string.default_notification_channel_id),
            "General Notifications",
            NotificationManager.IMPORTANCE_HIGH
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(starterChannel)
        manager.createNotificationChannel(fcmChannel)
    }

}