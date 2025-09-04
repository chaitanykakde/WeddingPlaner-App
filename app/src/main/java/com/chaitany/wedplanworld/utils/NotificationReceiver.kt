package com.chaitany.wedplanworld.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.chaitany.wedplanworld.R

class NotificationReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: "Wedding Reminder"
        val message = intent.getStringExtra("message") ?: "Don't forget your wedding task!"
        val notificationId = intent.getIntExtra("notificationId", 0)
        
        showNotification(context, title, message, notificationId)
    }
    
    private fun showNotification(context: Context, title: String, message: String, notificationId: Int) {
        val notification = NotificationCompat.Builder(context, NotificationHelper.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_wedding_rings)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .build()
        
        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (e: SecurityException) {
            // Handle notification permission not granted
            e.printStackTrace()
        }
    }
}
