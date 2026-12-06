package com.example.netpulse

import com.example.netpulse.widget.WidgetStatus
import com.example.netpulse.widget.buildWidgetSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetSnapshotTest {

    @Test
    fun buildWidgetSnapshot_activeStateFormatsLiveSpeedsAndTodayUsage() {
        val snap = buildWidgetSnapshot(
            live = LiveMonitorSnapshot(
                isMonitoring = true,
                isConnected = true,
                downloadBps = 2.0 * 1024 * 1024,
                uploadBps = 512.0 * 1024
            ),
            monitoringPrefEnabled = true,
            todayUsage = DailyUsage("2026-12-06", 1024L * 1024L * 1024L, 512L * 1024L * 1024L),
            useDynamicColor = false
        )

        assertEquals(WidgetStatus.ACTIVE, snap.status)
        assertEquals("2.0 MB/s", snap.downloadSpeedText)
        assertEquals("512.0 KB/s", snap.uploadSpeedText)
        assertEquals("1.00 GB", snap.todayDownloadText)
        assertEquals("512.00 MB", snap.todayUploadText)
        assertTrue(snap.hasTodayUsage)
    }

    @Test
    fun buildWidgetSnapshot_stoppedStateHidesLiveSpeedAndHandlesEmptyUsage() {
        val snap = buildWidgetSnapshot(
            live = LiveMonitorSnapshot(isMonitoring = false, isConnected = true),
            monitoringPrefEnabled = false,
            todayUsage = null,
            useDynamicColor = true
        )

        assertEquals(WidgetStatus.STOPPED, snap.status)
        assertEquals("--", snap.downloadSpeedText)
        assertEquals("--", snap.uploadSpeedText)
        assertFalse(snap.hasTodayUsage)
        assertTrue(snap.useDynamicColor)
    }

    @Test
    fun buildWidgetSnapshot_offlineStateReportsOfflineEvenWhenMonitoring() {
        val snap = buildWidgetSnapshot(
            live = LiveMonitorSnapshot(
                isMonitoring = true,
                isConnected = false,
                downloadBps = 5000.0,
                uploadBps = 1000.0
            ),
            monitoringPrefEnabled = true,
            todayUsage = null,
            useDynamicColor = false
        )

        assertEquals(WidgetStatus.OFFLINE, snap.status)
        assertEquals("--", snap.downloadSpeedText)
        assertEquals("--", snap.uploadSpeedText)
    }
}
