package com.example.healthpilotaiapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// 健康记录实体，用于演示本地存储能力
@Entity(tableName = "health_records")
data class HealthRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val moduleType: String,
    val summary: String,
    val createdAt: Long
)
