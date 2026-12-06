package com.example.netpulse

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Immutable real-time telemetry state published by SpeedMonitorService to Compose UI. */
data class LiveMonitorSnapshot(
    val isMonitoring: Boolean = false,
    val isConnected: Boolean = true,
    val downloadBps: Double = 0.0,
    val uploadBps: Double = 0.0
)

object SpeedMonitorState {
    private val _snapshot = MutableStateFlow(LiveMonitorSnapshot())
    val snapshot: StateFlow<LiveMonitorSnapshot> = _snapshot.asStateFlow()

    fun updateStatus(isMonitoring: Boolean, isConnected: Boolean) {
        _snapshot.update { current ->
            if (!isMonitoring) {
                LiveMonitorSnapshot(
                    isMonitoring = false,
                    isConnected = isConnected,
                    downloadBps = 0.0,
                    uploadBps = 0.0
                )
            } else {
                current.copy(
                    isMonitoring = true,
                    isConnected = isConnected,
                    downloadBps = if (isConnected) current.downloadBps else 0.0,
                    uploadBps = if (isConnected) current.uploadBps else 0.0
                )
            }
        }
    }

    fun updateSpeeds(downloadBps: Double, uploadBps: Double) {
        _snapshot.update {
            it.copy(
                isMonitoring = true,
                isConnected = true,
                downloadBps = downloadBps.coerceAtLeast(0.0),
                uploadBps = uploadBps.coerceAtLeast(0.0)
            )
        }
    }
}
