package com.lievito.app.feature_starters.notification

import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import android.Manifest
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.app.TaskStackBuilder
import androidx.core.net.toUri
import com.lievito.app.MainActivity
import com.lievito.app.R
import java.util.Calendar
import java.util.Locale
import kotlin.jvm.java


class StarterReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val starterName = inputData.getString("starterName") ?: "Your starter"
        //val reminderDays = inputData.getStringArray("reminderDays") ?: emptyArray<String>()
        val reminderDays = inputData.getString("reminderDays")?.split(",")?.toSet() ?: emptySet()

                /*
        val calendar = Calendar.getInstance()
        val dayOfWeek = calendar.getDisplayName(
            Calendar.DAY_OF_WEEK,
            Calendar.LONG,
            Locale.ENGLISH
        )
        if (reminderDays.isNotEmpty() && !reminderDays.contains(dayOfWeek)) {
            return Result.success()
        } */

        val today = Calendar.getInstance().getDisplayName(
            Calendar.DAY_OF_WEEK, Calendar.LONG, Locale.ENGLISH
        ) ?: ""

        if (reminderDays.isEmpty() || today in reminderDays) {

            val starterId = inputData.getString("starterId") ?: ""
            val intent = Intent(
                Intent.ACTION_VIEW,
                "lievito://starter/$starterId".toUri()
            ).apply {
                setClass(applicationContext, MainActivity::class.java)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }

            val pendingIntent = TaskStackBuilder.create(applicationContext).run {
                addNextIntentWithParentStack(intent)
                getPendingIntent(
                    0,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            }

            val notification = NotificationCompat.Builder(applicationContext, "starter_reminder")
                .setSmallIcon(R.drawable.ic_alarm)
                .setContentTitle("$starterName needs feeding")
                .setContentText("Remember to feed your starter today!")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(false)
                .build()

            if (ActivityCompat.checkSelfPermission(
                    applicationContext,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                NotificationManagerCompat.from(applicationContext).notify(
                    starterId.hashCode(),
                    notification
                )
            }
        }
        return Result.success()
    }
}