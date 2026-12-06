package com.example.netpulse.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Battery-safe widget refresh coordinator.
 * Invoked only on meaningful state transitions (Start/Stop, connectivity changes,
 * 10-second Room flush while screen is on, or explicit user refresh tap).
 */
object NetPulseWidgetUpdater {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun requestUpdate(context: Context) {
        val appContext = context.applicationContext
        scope.launch {
            updateNow(appContext)
        }
    }

    suspend fun updateNow(context: Context) {
        try {
            NetPulseWidget().updateAll(context.applicationContext)
        } catch (_: Exception) {
            // Avoid crashing background service if launcher or AppWidgetHost is unavailable.
        }
    }
}
