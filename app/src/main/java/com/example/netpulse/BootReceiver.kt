package com.example.netpulse

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        if (!AppSettings.isMonitoringEnabled(context)) return

        try {
            SpeedMonitorService.start(context)
        } catch (_: Exception) {
            // OEM background restrictions may block startForegroundService from boot.
        }
    }
}
