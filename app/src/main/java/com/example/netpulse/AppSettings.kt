package com.example.netpulse

import android.content.Context

/** Centralized local preferences for NetPulse. */
object AppSettings {
    private const val PREFS = "netpulse_settings"
    private const val KEY_MONITORING = "monitoring_enabled"
    private const val KEY_DARK = "dark_theme"
    private const val KEY_DYNAMIC_COLOR = "dynamic_color"
    private const val KEY_SPLIT = "split_notifications"
    private const val KEY_PREMIUM = "premium_cached"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isMonitoringEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_MONITORING, false)

    fun setMonitoringEnabled(context: Context, enabled: Boolean) =
        prefs(context).edit().putBoolean(KEY_MONITORING, enabled).apply()

    fun isDarkTheme(context: Context): Boolean =
        prefs(context).getBoolean(KEY_DARK, true)

    fun setDarkTheme(context: Context, enabled: Boolean) =
        prefs(context).edit().putBoolean(KEY_DARK, enabled).apply()

    fun isDynamicColor(context: Context): Boolean =
        prefs(context).getBoolean(KEY_DYNAMIC_COLOR, false)

    fun setDynamicColor(context: Context, enabled: Boolean) =
        prefs(context).edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply()

    fun isSplitNotifications(context: Context): Boolean =
        prefs(context).getBoolean(KEY_SPLIT, false)

    fun setSplitNotifications(context: Context, enabled: Boolean) =
        prefs(context).edit().putBoolean(KEY_SPLIT, enabled).apply()

    fun setPremiumCached(context: Context, premium: Boolean) =
        prefs(context).edit().putBoolean(KEY_PREMIUM, premium).apply()

    /** In debug builds Pro features are unlocked for testing; release relies on Play Billing. */
    fun isPremium(context: Context): Boolean =
        BuildConfig.DEBUG || prefs(context).getBoolean(KEY_PREMIUM, false)
}
