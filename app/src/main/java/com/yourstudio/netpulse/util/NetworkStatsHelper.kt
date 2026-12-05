package com.yourstudio.netpulse.util

import android.app.AppOpsManager
import android.app.usage.NetworkStats
import android.app.usage.NetworkStatsManager
import android.content.Context
import android.net.ConnectivityManager
import android.os.Build
import android.os.Process

/**
 * أساس استهلاك كل تطبيق (غير مستخدم حاليًا).
 * عند تفعيله أضف في الـ Manifest:
 *   <uses-permission android:name="android.permission.PACKAGE_USAGE_STATS" tools:ignore="ProtectedPermissions" />
 * (مع xmlns:tools) ووجّه المستخدم إلى Settings.ACTION_USAGE_ACCESS_SETTINGS.
 */
object NetworkStatsHelper {

    fun hasUsageAccess(context: Context): Boolean {
        val ops = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ops.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            ops.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    /** استهلاك كل تطبيق (Rx, Tx) على بيانات الجوال في فترة محددة. يحتاج Usage Access. */
    fun getPerAppMobileUsage(
        context: Context,
        startMs: Long,
        endMs: Long
    ): Map<Int, Pair<Long, Long>> {
        if (!hasUsageAccess(context)) return emptyMap()

        val nsm = context.getSystemService(Context.NETWORK_STATS_SERVICE) as NetworkStatsManager
        val result = mutableMapOf<Int, Pair<Long, Long>>()

        try {
            val bucket = NetworkStats.Bucket()
            val stats = nsm.querySummary(ConnectivityManager.TYPE_MOBILE, null, startMs, endMs)
            while (stats.hasNextBucket()) {
                stats.getNextBucket(bucket)
                val uid = bucket.uid
                if (uid < 10000) continue   // تجاهل عمليات النظام
                val (prevRx, prevTx) = result[uid] ?: Pair(0L, 0L)
                result[uid] = Pair(prevRx + bucket.rxBytes, prevTx + bucket.txBytes)
            }
            stats.close()
        } catch (_: Exception) {
        }

        return result
    }
}
