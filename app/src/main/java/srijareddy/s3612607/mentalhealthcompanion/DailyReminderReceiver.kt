package srijareddy.s3612607.mentalhealthcompanion

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

object DailyReminderManager {
    private const val PREFS = "daily_reminders"
    private const val CHANNEL_ID = "wellness_reminders"

    data class ReminderType(
        val id: Int,
        val key: String,
        val title: String,
        val message: String
    )

    val types = listOf(
        ReminderType(101, "mood", "Mood check-in", "Take a moment to notice how you’re feeling."),
        ReminderType(102, "journal", "Journal reminder", "Make a little space for your thoughts today."),
        ReminderType(103, "practice", "Mindful moment", "Pause for a breathing or meditation break.")
    )

    fun isEnabled(context: Context, type: ReminderType): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean("${type.key}_enabled", false)

    fun getHour(context: Context, type: ReminderType): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getInt("${type.key}_hour", 20)

    fun getMinute(context: Context, type: ReminderType): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getInt("${type.key}_minute", 0)

    fun setEnabled(context: Context, type: ReminderType, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean("${type.key}_enabled", enabled)
            .apply()

        if (enabled) schedule(context, type) else cancel(context, type)
    }

    fun setTime(context: Context, type: ReminderType, hour: Int, minute: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putInt("${type.key}_hour", hour)
            .putInt("${type.key}_minute", minute)
            .apply()

        if (isEnabled(context, type)) schedule(context, type)
    }

    fun rescheduleEnabled(context: Context) {
        types.filter { isEnabled(context, it) }.forEach { schedule(context, it) }
    }

    private fun schedule(context: Context, type: ReminderType) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = pendingIntent(context, type)

        val now = Calendar.getInstance()
        val trigger = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, getHour(context, type))
            set(Calendar.MINUTE, getMinute(context, type))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now.timeInMillis) add(Calendar.DAY_OF_YEAR, 1)
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            trigger.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    private fun cancel(context: Context, type: ReminderType) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent(context, type))
    }

    private fun pendingIntent(context: Context, type: ReminderType): PendingIntent {
        val intent = Intent(context, DailyReminderReceiver::class.java).apply {
            putExtra("reminder_id", type.id)
            putExtra("title", type.title)
            putExtra("message", type.message)
        }

        return PendingIntent.getBroadcast(
            context,
            type.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun showNotification(context: Context, id: Int, title: String, message: String) {
        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    "Wellness reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Daily reminders for your wellness routines"
                }
            )
        }

        val notification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            android.app.Notification.Builder(context, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            android.app.Notification.Builder(context)
        }
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .build()

        manager.notify(id, notification)
    }
}

class DailyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        DailyReminderManager.showNotification(
            context = context,
            id = intent.getIntExtra("reminder_id", 100),
            title = intent.getStringExtra("title") ?: "Wellness reminder",
            message = intent.getStringExtra("message") ?: "Take a moment for yourself."
        )
    }
}

class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            DailyReminderManager.rescheduleEnabled(context)
        }
    }
}