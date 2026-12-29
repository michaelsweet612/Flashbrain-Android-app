package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.FlushBrainContent
import com.example.data.ReminderFrequency
import java.util.Calendar

object ThroneNotificationManager {
    const val CHANNEL_ID = "flushbrain_throne_reminders"
    private const val REPEATING_REQUEST_CODE = 4001
    private const val QUICK_DEMO_REQUEST_CODE = 4002
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = context.getString(R.string.notif_channel_desc)
            }
            manager?.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showReminderNotification(
        context: Context,
        title: String? = null,
        body: String? = null,
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val (pickedTitle, pickedBody) = FlushBrainContent.randomReminderCopy()
        val finalTitle = title ?: pickedTitle
        val finalBody = body ?: pickedBody

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_crown)
            .setContentTitle(finalTitle)
            .setContentText(finalBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(finalBody))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        return try {
            val notificationId = (System.currentTimeMillis() % 100000L).toInt()
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun scheduleRepeatingReminder(context: Context, frequency: ReminderFrequency) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildReceiverPendingIntent(context, REPEATING_REQUEST_CODE, null, null)

        val triggerAtMillis = when (frequency) {
            ReminderFrequency.EVERY_2_HOURS -> System.currentTimeMillis() + 2 * 60 * 60 * 1000L
            ReminderFrequency.EVERY_4_HOURS -> System.currentTimeMillis() + 4 * 60 * 60 * 1000L
            ReminderFrequency.DAILY_MORNING -> nextHourOfDayMillis(9, 0)
            ReminderFrequency.DAILY_EVENING -> nextHourOfDayMillis(20, 0)
        }
        val intervalMillis = when (frequency) {
            ReminderFrequency.EVERY_2_HOURS -> 2 * 60 * 60 * 1000L
            ReminderFrequency.EVERY_4_HOURS -> 4 * 60 * 60 * 1000L
            ReminderFrequency.DAILY_MORNING,
            ReminderFrequency.DAILY_EVENING,
            -> AlarmManager.INTERVAL_DAY
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            intervalMillis,
            pendingIntent,
        )
    }

    fun scheduleQuickDemoReminder(context: Context, delaySeconds: Int = 10) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildReceiverPendingIntent(
            context = context,
            requestCode = QUICK_DEMO_REQUEST_CODE,
            title = context.getString(R.string.notif_demo_title),
            body = context.getString(R.string.notif_demo_body),
        )
        alarmManager.set(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + delaySeconds * 1000L,
            pendingIntent,
        )
    }

    fun cancelReminders(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val repeating = buildReceiverPendingIntent(context, REPEATING_REQUEST_CODE, null, null)
        alarmManager.cancel(repeating)
    }

    private fun buildReceiverPendingIntent(
        context: Context,
        requestCode: Int,
        title: String?,
        body: String?,
    ): PendingIntent {
        val intent = Intent(context, ThroneReminderReceiver::class.java).apply {
            if (title != null) putExtra(EXTRA_TITLE, title)
            if (body != null) putExtra(EXTRA_BODY, body)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun nextHourOfDayMillis(hour24: Int, minute: Int): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour24)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return cal.timeInMillis
    }
}

class ThroneReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(ThroneNotificationManager.EXTRA_TITLE)
        val body = intent.getStringExtra(ThroneNotificationManager.EXTRA_BODY)
        ThroneNotificationManager.showReminderNotification(context, title, body)
    }
}
