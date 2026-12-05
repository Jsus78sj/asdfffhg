package com.yourstudio.netpulse.data

import android.content.Context

object Prefs {
    private const val FILE = "netpulse_prefs"
    private const val KEY_MONITORING = "monitoring_enabled"

    fun isMonitoringEnabled(context: Context): Boolean =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .getBoolean(KEY_MONITORING, true)

    fun setMonitoringEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_MONITORING, enabled)
            .apply()
    }
}
