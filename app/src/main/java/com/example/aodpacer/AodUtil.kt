package com.example.aodpacer

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.os.SystemClock
import android.util.Log

object AodUtil {

    // Fungsi untuk memulai Loop
    fun startLoop(context: Context) {
        Log.d("AOD_PACER", "Starting Loop...")
        // 1. Kirim sinyal eksekusi SEKARANG juga (tanpa menunggu)
        val intent = Intent(context, AodTriggerReceiver::class.java)
        context.sendBroadcast(intent)
    }

    // Fungsi untuk mematikan Loop (Saat cabut charger)
    fun stopLoop(context: Context) {
        Log.d("AOD_PACER", "Stopping Loop...")
        val am = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, AodTriggerReceiver::class.java)

        // Buat PendingIntent yang SAMA PERSIS dengan yang dibuat saat schedule
        val pi = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Batalkan Alarm
        am.cancel(pi)
        pi.cancel()
    }

    // Fungsi Cek Status Baterai
    fun isCharging(context: Context): Boolean {
        val batteryStatus: Intent? = context.registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        return status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
    }

    // Fungsi Jadwal Ulang (Dipanggil oleh Receiver)
    fun scheduleNext(context: Context) {
        val am = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, AodTriggerReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Interval 20 Detik
        val triggerAt = SystemClock.elapsedRealtime() + 20000L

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