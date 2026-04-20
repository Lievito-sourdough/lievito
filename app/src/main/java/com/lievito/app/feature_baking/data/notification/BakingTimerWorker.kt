package com.lievito.app.feature_baking.data.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters

/**
 * Worker class for scheduling baking timer notifications.
 */
class BakingTimerWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val recipeName = inputData.getString(KEY_RECIPE_NAME) ?: "Recipe"
        val stepName = inputData.getString(KEY_STEP_NAME) ?: "Step"
        val bakingId = inputData.getString(KEY_BAKING_ID) ?: ""

        scheduleAlarm(applicationContext, recipeName, stepName, bakingId)

        return Result.success()
    }

    private fun scheduleAlarm(
        context: Context,
        recipeName: String,
        stepName: String,
        bakingId: String
    ) {
        val alarmIntent = Intent(context, BakingAlarmReceiver::class.java).apply {
            action = ACTION_TIMER_ALARM
            putExtra(EXTRA_RECIPE_NAME, recipeName)
            putExtra(EXTRA_STEP_NAME, stepName)
            putExtra(EXTRA_BAKING_ID, bakingId)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            alarmIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime = inputData.getLong(KEY_TRIGGER_TIME, 0L)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(triggerTime, pendingIntent),
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setAlarmClock(
                AlarmManager.AlarmClockInfo(triggerTime, pendingIntent),
                pendingIntent
            )
        }
    }

    companion object {
        private const val REQUEST_CODE = 1001
        const val CHANNEL_ID = "baking_timer_channel"
        const val NOTIFICATION_ID = 1001
        const val KEY_RECIPE_NAME = "recipe_name"
        const val KEY_STEP_NAME = "step_name"
        const val KEY_BAKING_ID = "baking_id"
        const val KEY_TRIGGER_TIME = "trigger_time"
        const val ACTION_TIMER_ALARM = "com.lievito.app.ACTION_TIMER_ALARM"
        const val EXTRA_RECIPE_NAME = "recipe_name"
        const val EXTRA_STEP_NAME = "step_name"
        const val EXTRA_BAKING_ID = "baking_id"
        private const val WORK_TAG = "baking_timer"

        fun schedule(
            context: Context,
            delayMillis: Long,
            recipeName: String,
            stepName: String,
            bakingId: String
        ) {
            val triggerTime = System.currentTimeMillis() + delayMillis

            val data = Data.Builder()
                .putString(KEY_RECIPE_NAME, recipeName)
                .putString(KEY_STEP_NAME, stepName)
                .putString(KEY_BAKING_ID, bakingId)
                .putLong(KEY_TRIGGER_TIME, triggerTime)
                .build()

            val workRequest = OneTimeWorkRequestBuilder<BakingTimerWorker>()
                .setInitialDelay(delayMillis, java.util.concurrent.TimeUnit.MILLISECONDS)
                .setInputData(data)
                .addTag(WORK_TAG)
                .build()

            WorkManager.getInstance(context).enqueue(workRequest)
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelAllWorkByTag(WORK_TAG)

            val alarmIntent = Intent(context, BakingAlarmReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE,
                alarmIntent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            pendingIntent?.let {
                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                alarmManager.cancel(it)
                it.cancel()
            }

            NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        }
    }
}

class BakingAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != BakingTimerWorker.ACTION_TIMER_ALARM) return

        val recipeName = intent.getStringExtra(BakingTimerWorker.EXTRA_RECIPE_NAME) ?: "Recipe"
        val stepName = intent.getStringExtra(BakingTimerWorker.EXTRA_STEP_NAME) ?: "Step"
        val bakingId = intent.getStringExtra(BakingTimerWorker.EXTRA_BAKING_ID) ?: ""

        createNotificationChannel(context)
        showNotification(context, recipeName, stepName, bakingId)
        playAlarmSound(context)
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                BakingTimerWorker.CHANNEL_ID,
                "Baking Timer",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for baking timer completion"
                enableVibration(true)
            }
            context.getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    private fun showNotification(
        context: Context,
        recipeName: String,
        stepName: String,
        bakingId: String
    ) {
        val openIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_OPEN
            putExtra(AlarmReceiver.EXTRA_BAKING_ID, bakingId)
        }
        val openPendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val dismissIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_DISMISS
        }
        val dismissPendingIntent = PendingIntent.getBroadcast(
            context,
            1,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, BakingTimerWorker.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Timer Complete!")
            .setContentText("$stepName - $recipeName")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(openPendingIntent)
            .addAction(android.R.drawable.ic_delete, "Stop", dismissPendingIntent)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
        }

        NotificationManagerCompat.from(context)
            .notify(BakingTimerWorker.NOTIFICATION_ID, notification)
    }

    private fun playAlarmSound(context: Context) {
        try {
            val player = android.media.MediaPlayer().apply {
                setDataSource(context, Settings.System.DEFAULT_ALARM_ALERT_URI)
                setAudioAttributes(
                    android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_ALARM)
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                isLooping = true
                prepare()
            }
            player.start()
            AlarmSoundHolder.player = player
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

object AlarmSoundHolder {
    var player: android.media.MediaPlayer? = null

    fun stop() {
        try {
            player?.apply {
                if (isPlaying) stop()
                release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        player = null
    }
}

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        NotificationManagerCompat.from(context).cancel(BakingTimerWorker.NOTIFICATION_ID)
        AlarmSoundHolder.stop()

        when (intent.action) {
            ACTION_OPEN -> {
                val bakingId = intent.getStringExtra(EXTRA_BAKING_ID)
                val launchIntent =
                    context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        data = android.net.Uri.parse("lievito://baking/$bakingId")
                    }
                launchIntent?.let { context.startActivity(it) }
            }
        }
    }

    companion object {
        const val ACTION_OPEN = "com.lievito.app.ACTION_TIMER_OPEN"
        const val ACTION_DISMISS = "com.lievito.app.ACTION_TIMER_DISMISS"
        const val EXTRA_BAKING_ID = "baking_id"
    }
}
