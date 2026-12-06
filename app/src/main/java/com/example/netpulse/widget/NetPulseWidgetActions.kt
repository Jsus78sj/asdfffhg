package com.example.netpulse.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import com.example.netpulse.AppSettings
import com.example.netpulse.SpeedMonitorService
import com.example.netpulse.SpeedMonitorState

/** Toggles SpeedMonitorService directly from the home screen widget and refreshes UI immediately. */
class ToggleMonitoringAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val currentlyActive = SpeedMonitorState.snapshot.value.isMonitoring ||
            AppSettings.isMonitoringEnabled(context)

        if (currentlyActive) {
            AppSettings.setMonitoringEnabled(context, false)
            SpeedMonitorState.updateStatus(
                isMonitoring = false,
                isConnected = SpeedMonitorState.snapshot.value.isConnected
            )
            try {
                SpeedMonitorService.stop(context)
            } catch (_: Exception) {
                // Service may already be stopped.
            }
        } else {
            AppSettings.setMonitoringEnabled(context, true)
            SpeedMonitorState.updateStatus(isMonitoring = true, isConnected = true)
            try {
                SpeedMonitorService.start(context)
            } catch (_: Exception) {
                // Some OEMs block background startForegroundService; user can tap widget body to open app.
            }
        }

        NetPulseWidgetUpdater.updateNow(context)
    }
}

/** Re-queries Room daily totals and live telemetry snapshot on demand. */
class RefreshWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        NetPulseWidgetUpdater.updateNow(context)
    }
}
