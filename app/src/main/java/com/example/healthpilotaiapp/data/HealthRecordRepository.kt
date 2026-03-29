package com.example.healthpilotaiapp.data

import android.content.Context
import com.example.healthpilotaiapp.core.OperationResult
import com.example.healthpilotaiapp.model.HealthModule

// 健康记录仓库，用于封装 Room 操作与异常处理
class HealthRecordRepository(
    context: Context
) {
    private val dao = HealthPilotDatabase.getInstance(context).healthRecordDao()

    suspend fun saveSampleRecord(module: HealthModule): OperationResult<Unit> {
        return try {
            val record = HealthRecordEntity(
                moduleType = module.type.name,
                summary = "${module.title}本地记录",
                createdAt = System.currentTimeMillis()
            )
            dao.insert(record)
            OperationResult.Success(Unit)
        } catch (exception: Exception) {
            // Room 读写异常时返回错误信息
            OperationResult.Failure("本地记录保存失败", exception)
        }
    }

    suspend fun latestSummary(): OperationResult<String> {
        return try {
            val records = dao.recentRecords()
            if (records.isEmpty()) {
                OperationResult.Failure("暂无本地记录")
            } else {
                OperationResult.Success(records.first().summary)
            }
        } catch (exception: Exception) {
            // Room 查询异常时返回错误信息
            OperationResult.Failure("本地记录读取失败", exception)
        }
    }
}
