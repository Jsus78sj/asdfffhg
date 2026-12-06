package com.example.netpulse.ui.format

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

data class SplitSpeed(
    val number: String,
    val unit: String
)

fun splitSpeed(bytesPerSecond: Double): SplitSpeed {
    val units = listOf("B/s", "KB/s", "MB/s", "GB/s")
    var value = bytesPerSecond.coerceAtLeast(0.0)
    var unitIndex = 0
    while (value >= 1024.0 && unitIndex < units.lastIndex) {
        value /= 1024.0
        unitIndex++
    }
    val formatted = if (unitIndex == 0) {
        String.format(Locale.US, "%.0f", value)
    } else {
        String.format(Locale.US, "%.1f", value)
    }
    return SplitSpeed(number = formatted, unit = units[unitIndex])
}

fun formatSpeed(bytesPerSecond: Double): String {
    val parts = splitSpeed(bytesPerSecond)
    return "${parts.number} ${parts.unit}"
}

fun formatCompactSpeed(bytesPerSecond: Double): String {
    val value = bytesPerSecond.coerceAtLeast(0.0)
    return when {
        value >= 1024.0 * 1024.0 -> {
            val mb = value / (1024.0 * 1024.0)
            if (mb < 10.0) String.format(Locale.US, "%.1fM", mb)
            else String.format(Locale.US, "%.0fM", mb)
        }
        value >= 1024.0 -> {
            val kb = value / 1024.0
            if (kb < 10.0) String.format(Locale.US, "%.1fK", kb)
            else String.format(Locale.US, "%.0fK", kb)
        }
        else -> String.format(Locale.US, "%.0fB", value)
    }
}

fun formatBytes(bytes: Long): String {
    val units = listOf("B", "KB", "MB", "GB", "TB")
    var value = bytes.coerceAtLeast(0L).toDouble()
    var unitIndex = 0
    while (value >= 1024.0 && unitIndex < units.lastIndex) {
        value /= 1024.0
        unitIndex++
    }
    val pattern = if (unitIndex == 0) "%.0f %s" else "%.2f %s"
    return String.format(Locale.US, pattern, value, units[unitIndex])
}

fun formatDisplayDate(isoDate: String, todayLabel: String): String {
    val today = LocalDate.now().toString()
    if (isoDate == today) return todayLabel
    return try {
        val parsed = LocalDate.parse(isoDate)
        parsed.format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))
    } catch (_: Exception) {
        isoDate
    }
}
