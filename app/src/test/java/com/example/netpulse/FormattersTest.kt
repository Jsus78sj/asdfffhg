package com.example.netpulse

import com.example.netpulse.ui.format.formatBytes
import com.example.netpulse.ui.format.formatCompactSpeed
import com.example.netpulse.ui.format.formatSpeed
import org.junit.Assert.assertEquals
import org.junit.Test

class FormattersTest {

    @Test
    fun formatSpeed_scalesBytesKilobytesMegabytes() {
        assertEquals("0 B/s", formatSpeed(0.0))
        assertEquals("512 B/s", formatSpeed(512.0))
        assertEquals("1.5 KB/s", formatSpeed(1536.0))
        assertEquals("2.0 MB/s", formatSpeed(2.0 * 1024 * 1024))
    }

    @Test
    fun formatCompactSpeed_clampsNegativeValues() {
        assertEquals("0B", formatCompactSpeed(-50.0))
        assertEquals("5.5K", formatCompactSpeed(5.5 * 1024))
        assertEquals("12M", formatCompactSpeed(12.3 * 1024 * 1024))
    }

    @Test
    fun formatBytes_formatsDailyTotals() {
        assertEquals("0 B", formatBytes(0L))
        assertEquals("1.00 KB", formatBytes(1024L))
        assertEquals("2.50 GB", formatBytes((2.5 * 1024 * 1024 * 1024).toLong()))
    }
}
