package com.example.aodpacer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

class ChargingReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return

        when (action) {
            Intent.ACTION_POWER_CONNECTED, Intent.ACTION_BOOT_COMPLETED -> {
                // Saat colok: Mulai Loop
                AodUtil.startLoop(context)
                // Toast untuk debugging (bisa dihapus nanti)
                Toast.makeText(context, "AOD Pacer: Connected", Toast.LENGTH_SHORT).show()
            }
            Intent.ACTION_POWER_DISCONNECTED -> {
                // Saat cabut: MATIKAN PAKSA ALARM
                AodUtil.stopLoop(context)
                Toast.makeText(context, "AOD Pacer: Disconnected", Toast.LENGTH_SHORT).show()
            }
        }
    }
}