package com.yourstudio.netpulse.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class UsageRepository(private val dao: DailyUsageDao) {

    private val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun todayKey(): String = fmt.format(Date())

    fun cutoffKey(daysBack: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysBack)
        return fmt.format(cal.time)
    }

    suspend fun getToday(): DailyUsage =
        dao.getByDate(todayKey()) ?: DailyUsage(date = todayKey())

    suspend fun save(usage: DailyUsage) = dao.upsert(usage)

    suspend fun getLast30Days(): List<DailyUsage> = dao.getLast30Days()

    suspend fun pruneOldData() = dao.deleteOlderThan(cutoffKey(30))
}
