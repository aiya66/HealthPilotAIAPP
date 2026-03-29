package com.example.healthpilotaiapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Room 数据库，集中管理本地存储
@Database(
    entities = [HealthRecordEntity::class],
    version = 1,
    exportSchema = false
)
abstract class HealthPilotDatabase : RoomDatabase() {
    abstract fun healthRecordDao(): HealthRecordDao

    companion object {
        @Volatile
        private var instance: HealthPilotDatabase? = null

        fun getInstance(context: Context): HealthPilotDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    HealthPilotDatabase::class.java,
                    "healthpilot.db"
                ).build().also { instance = it }
            }
        }
    }
}
