package com.yourstudio.netpulse.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [DailyUsage::class], version = 1, exportSchema = false)
abstract class NetPulseDatabase : RoomDatabase() {

    abstract fun dailyUsageDao(): DailyUsageDao

    companion object {
        @Volatile private var INSTANCE: NetPulseDatabase? = null

        fun getInstance(context: Context): NetPulseDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NetPulseDatabase::class.java,
                    "netpulse_db"
                ).build().also { INSTANCE = it }
            }
    }
}
