package com.example.healthpilotaiapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

// Room 数据访问接口
@Dao
interface HealthRecordDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: HealthRecordEntity)

    @Query("SELECT * FROM health_records ORDER BY createdAt DESC LIMIT 20")
    suspend fun recentRecords(): List<HealthRecordEntity>
}
