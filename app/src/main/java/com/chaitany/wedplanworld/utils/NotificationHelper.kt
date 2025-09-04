package com.chaitany.wedplanworld.utils

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import com.chaitany.wedplanworld.R
import java.util.*

object NotificationHelper {
    
    const val CHANNEL_ID = "wedding_reminders"
    const val CHANNEL_NAME = "Wedding Reminders"
    const val CHANNEL_DESCRIPTION = "Notifications for wedding planning tasks and reminders"
    
    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESCRIPTION
                enableLights(true)
                enableVibration(true)
            }
            
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    fun scheduleWeddingReminder(
        context: Context,
        title: String,
        message: String,
        triggerTime: Long,
        notificationId: Int
    ) {
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra("title", title)
            putExtra("message", message)
            putExtra("notificationId", notificationId)
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            // Handle exact alarm permission not granted
            e.printStackTrace()
        }
    }
    
    fun scheduleWeddingCountdownReminders(context: Context, weddingDate: Long) {
        val calendar = Calendar.getInstance()
        val weddingCalendar = Calendar.getInstance().apply { timeInMillis = weddingDate }
        
        // Schedule reminders at different intervals before wedding
        val reminderIntervals = listOf(
            Pair(30, "30 days until your wedding! Time to finalize details."),
            Pair(14, "2 weeks to go! Confirm all vendors and arrangements."),
            Pair(7, "One week left! Final preparations and rehearsal time."),
            Pair(3, "3 days to go! Pack for honeymoon and relax."),
            Pair(1, "Tomorrow is your big day! Get a good night's sleep."),
            Pair(0, "🎉 It's your wedding day! Congratulations!")
        )
        
        reminderIntervals.forEach { (daysBeforeWedding, message) ->
            val reminderCalendar = Calendar.getInstance().apply {
                timeInMillis = weddingDate
                add(Calendar.DAY_OF_YEAR, -daysBeforeWedding)
                set(Calendar.HOUR_OF_DAY, 9) // 9 AM reminder
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
            }
            
            // Only schedule if the reminder time is in the future
            if (reminderCalendar.timeInMillis > calendar.timeInMillis) {
                val title = if (daysBeforeWedding == 0) "Wedding Day!" else "Wedding Reminder"
                scheduleWeddingReminder(
                    context,
                    title,
                    message,
                    reminderCalendar.timeInMillis,
                    1000 + daysBeforeWedding // Unique notification ID
                )
            }
        }
    }
    
    fun scheduleTaskReminder(
        context: Context,
        taskTitle: String,
        reminderTime: Long,
        taskId: Int
    ) {
        val message = "Don't forget: $taskTitle"
        scheduleWeddingReminder(
            context,
            "Task Reminder",
            message,
            reminderTime,
            2000 + taskId // Unique notification ID for tasks
        )
    }
    
    fun cancelNotification(context: Context, notificationId: Int) {
        val intent = Intent(context, NotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent)
        
        // Also cancel the notification if it's already shown
        NotificationManagerCompat.from(context).cancel(notificationId)
    }
    
    fun hasNotificationPermission(context: Context): Boolean {
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
}
