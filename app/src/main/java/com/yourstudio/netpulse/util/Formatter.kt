package com.yourstudio.netpulse.util

import java.util.Locale

object Formatter {

    fun speed(bps: Long): String = when {
        bps < 1_024L     -> "$bps B/s"
        bps < 1_048_576L -> String.format(Locale.US, "%.1f KB/s", bps / 1_024.0)
        else             -> String.format(Locale.US, "%.1f MB/s", bps / 1_048_576.0)
    }

    fun bytes(b: Long): String = when {
        b < 1_024L         -> "$b B"
        b < 1_048_576L     -> String.format(Locale.US, "%.1f KB", b / 1_024.0)
        b < 1_073_741_824L -> String.format(Locale.US, "%.1f MB", b / 1_048_576.0)
        else               -> String.format(Locale.US, "%.2f GB", b / 1_073_741_824.0)
    }
}
