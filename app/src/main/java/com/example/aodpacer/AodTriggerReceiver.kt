package com.example.aodpacer

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.Person

class AodTriggerReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // Cek lagi apakah benar-benar charging (Double Check)
        if (AodUtil.isCharging(context)) {
            sendDiscordStyleNotification(context)
            // Jadwalkan putaran berikutnya
            AodUtil.scheduleNext(context)
        } else {
            // Jika ternyata tidak charging (misal glitch), matikan loop
            AodUtil.stopLoop(context)
        }
    }

    private fun sendDiscordStyleNotification(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val channelId = "aod_pacer_discord_mode"

        val channel = NotificationChannel(channelId, "Battery Sync", NotificationManager.IMPORTANCE_HIGH).apply {
            setSound(null, null)
            enableVibration(false)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(channel)

        val person = Person.Builder().setName("System").build()
        val style = NotificationCompat.MessagingStyle(person)
            .addMessage("Syncing...", System.currentTimeMillis(), person)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_charging)
            .setStyle(style)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setTimeoutAfter(2000)
            .build()

        manager.notify(777, notification)
    }
}