package com.example.aodpacer

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat

class AodTriggerReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (AodUtil.isCharging(context)) {
            sendNotification(context)
            AodUtil.scheduleNext(context)
        } else {
            Log.d("AOD_PACER", "Not charging, stopping loop.")
            AodUtil.stopLoop(context)
        }
    }

    private fun sendNotification(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val channelId = "aod_pacer_charging"
        val timeout = 5000L
        val title = "Charging..."

        val channel = NotificationChannel(channelId, "Charging", NotificationManager.IMPORTANCE_HIGH).apply {
            setSound(null, null)
            enableVibration(false)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(channel)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_charging)
            .setContentTitle(title)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setTimeoutAfter(timeout)
            .build()

        manager.notify(777, notification)
    }
}