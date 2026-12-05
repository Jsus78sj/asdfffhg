package com.yourstudio.netpulse.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface DailyUsageDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(usage: DailyUsage)

    @Query("SELECT * FROM daily_usage WHERE date = :date LIMIT 1")
    suspend fun getByDate(date: String): DailyUsage?

    @Query("SELECT * FROM daily_usage ORDER BY date DESC LIMIT 30")
    suspend fun getLast30Days(): List<DailyUsage>

    @Query("DELETE FROM daily_usage WHERE date < :cutoff")
    suspend fun deleteOlderThan(cutoff: String)
}
