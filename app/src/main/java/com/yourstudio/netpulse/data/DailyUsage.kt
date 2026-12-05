package com.yourstudio.netpulse.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_usage")
data class DailyUsage(
    @PrimaryKey val date: String,          // "YYYY-MM-DD"
    val mobileRxBytes: Long = 0L,
    val mobileTxBytes: Long = 0L,
    val wifiRxBytes:   Long = 0L,
    val wifiTxBytes:   Long = 0L
) {
    val totalMobile: Long get() = mobileRxBytes + mobileTxBytes
    val totalWifi:   Long get() = wifiRxBytes   + wifiTxBytes
    val totalAll:    Long get() = totalMobile   + totalWifi
}
