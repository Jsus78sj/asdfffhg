package com.example.netpulse

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "daily_usage")
data class DailyUsage(
    @PrimaryKey
    val date: String, // yyyy-MM-dd
    val receivedBytes: Long,
    val transmittedBytes: Long
)

@Dao
interface DailyUsageDao {
    @Query(
        """
        SELECT * FROM daily_usage
        WHERE date >= :fromDate
        ORDER BY date ASC
        """
    )
    fun observeSince(fromDate: String): Flow<List<DailyUsage>>

    @Query("SELECT * FROM daily_usage WHERE date = :date LIMIT 1")
    suspend fun getByDate(date: String): DailyUsage?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(usage: DailyUsage)

    @Query("DELETE FROM daily_usage WHERE date < :cutoffDate")
    suspend fun deleteBefore(cutoffDate: String)
}

@Database(
    entities = [DailyUsage::class],
    version = 1,
    exportSchema = false
)
abstract class UsageDatabase : RoomDatabase() {

    abstract fun dailyUsageDao(): DailyUsageDao

    companion object {
        @Volatile
        private var instance: UsageDatabase? = null

        fun get(context: Context): UsageDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    UsageDatabase::class.java,
                    "netpulse_usage.db"
                ).build().also { instance = it }
            }
    }
}
