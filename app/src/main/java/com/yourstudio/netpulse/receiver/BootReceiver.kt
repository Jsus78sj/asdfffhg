package com.yourstudio.netpulse.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import com.yourstudio.netpulse.data.Prefs
import com.yourstudio.netpulse.service.SpeedMonitorService

/**
 * specialUse غير مقيَّد من BOOT_COMPLETED في أندرويد 15
 * (المقيَّدة: dataSync, camera, mediaPlayback, phoneCall, mediaProjection, microphone).
 * ملاحظة: التطبيق لا يستقبل BOOT_COMPLETED إذا لم يُفتح مرة بعد التثبيت أو بعد "فرض الإيقاف".
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        if (!Prefs.isMonitoringEnabled(context)) return   // المستخدم أطفأ المراقبة

        try {
            ContextCompat.startForegroundService(
                context,
                Intent(context, SpeedMonitorService::class.java)
            )
        } catch (e: Exception) {
            Log.w("BootReceiver", "تعذّر تشغيل الخدمة بعد الإقلاع", e)
        }
    }
}
