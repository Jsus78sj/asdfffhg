package com.example.netpulse.widget

import com.example.netpulse.DailyUsage
import com.example.netpulse.LiveMonitorSnapshot
import com.example.netpulse.ui.format.formatBytes
import com.example.netpulse.ui.format.formatSpeed

enum class WidgetStatus {
    ACTIVE,
    OFFLINE,
    STOPPED
}

data class NetPulseWidgetSnapshot(
    val status: WidgetStatus,
    val downloadSpeedText: String,
    val uploadSpeedText: String,
    val todayDownloadText: String,
    val todayUploadText: String,
    val todayTotalText: String,
    val hasTodayUsage: Boolean,
    val useDynamicColor: Boolean
)

/** Pure mapper from live telemetry + Room daily record to immutable widget UI model. */
fun buildWidgetSnapshot(
    live: LiveMonitorSnapshot,
    monitoringPrefEnabled: Boolean,
    todayUsage: DailyUsage?,
    useDynamicColor: Boolean
): NetPulseWidgetSnapshot {
    val isMonitoring = live.isMonitoring || monitoringPrefEnabled
    val status = when {
        !isMonitoring -> WidgetStatus.STOPPED
        !live.isConnected -> WidgetStatus.OFFLINE
        else -> WidgetStatus.ACTIVE
    }

    val showLiveSpeed = status == WidgetStatus.ACTIVE
    val dlText = if (showLiveSpeed) formatSpeed(live.downloadBps) else "--"
    val ulText = if (showLiveSpeed) formatSpeed(live.uploadBps) else "--"

    val rxBytes = todayUsage?.receivedBytes ?: 0L
    val txBytes = todayUsage?.transmittedBytes ?: 0L
    val totalBytes = rxBytes + txBytes

    return NetPulseWidgetSnapshot(
        status = status,
        downloadSpeedText = dlText,
        uploadSpeedText = ulText,
        todayDownloadText = formatBytes(rxBytes),
        todayUploadText = formatBytes(txBytes),
        todayTotalText = formatBytes(totalBytes),
        hasTodayUsage = totalBytes > 0L,
        useDynamicColor = useDynamicColor
    )
}
