package com.example.aodpacer

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.os.SystemClock
import android.util.Log

object AodUtil {

    fun startLoop(context: Context) {
        if (isRunning(context)) return
        Log.d("AOD_PACER", "Starting Loop...")

        val intent = Intent(context, AodTriggerReceiver::class.java)
        context.sendBroadcast(intent)
    }

    fun stopLoop(context: Context) {
        Log.d("AOD_PACER", "Stopping Loop...")

        val am = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, AodTriggerReceiver::class.java)

        val pi = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        am.cancel(pi)
        pi.cancel()
    }

    fun isRunning(context: Context): Boolean {
        val intent = Intent(context, AodTriggerReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        return pi != null
    }

    fun isCharging(context: Context): Boolean {
        val batteryStatus: Intent? = context.registerReceiver(
            null,
            android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        return status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
    }

    fun scheduleNext(context: Context) {
        val am = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, AodTriggerReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val wakeDuration = 5000L
        val sleepDuration = 10000L

        val triggerAt = SystemClock.elapsedRealtime() + wakeDuration + sleepDuration

        try {
            if (am.canScheduleExactAlarms()) {
                am.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pi)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pi)
            }
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pi)
        }
    }
}