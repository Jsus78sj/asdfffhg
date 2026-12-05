package com.yourstudio.netpulse.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.yourstudio.netpulse.service.SpeedMonitorService

/** يُسجَّل برمجيًا من داخل الخدمة فقط (النظام لا يرسل SCREEN_ON/OFF للمستقبلات الثابتة). */
class ScreenStateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_SCREEN_OFF -> SpeedMonitorService.onScreenOff()
            Intent.ACTION_SCREEN_ON  -> SpeedMonitorService.onScreenOn()
        }
    }
}
