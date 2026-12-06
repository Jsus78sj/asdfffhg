package com.example.netpulse

import android.content.Context
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class UsageRepository(context: Context) {
    private val dao = UsageDatabase.get(context).dailyUsageDao()

    fun observeLast30Days() =
        dao.observeSince(dateString(LocalDate.now().minusDays(29)))

    suspend fun getTodayUsage(): DailyUsage? =
        dao.getByDate(dateString(LocalDate.now()))

    suspend fun addSample(
        receivedDelta: Long,
        transmittedDelta: Long
    ) {
        if (receivedDelta < 0 || transmittedDelta < 0) return

        val today = dateString(LocalDate.now())
        val old = dao.getByDate(today)

        dao.upsert(
            DailyUsage(
                date = today,
                receivedBytes = (old?.receivedBytes ?: 0L) + receivedDelta,
                transmittedBytes = (old?.transmittedBytes ?: 0L) + transmittedDelta
            )
        )
    }

    suspend fun pruneOldData() {
        val cutoff = dateString(LocalDate.now().minusDays(29))
        dao.deleteBefore(cutoff)
    }

    private fun dateString(date: LocalDate): String =
        date.format(DateTimeFormatter.ISO_LOCAL_DATE)
}
