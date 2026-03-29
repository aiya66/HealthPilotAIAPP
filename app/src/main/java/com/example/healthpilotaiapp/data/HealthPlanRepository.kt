package com.example.healthpilotaiapp.data

import com.example.healthpilotaiapp.core.OperationResult
import com.example.healthpilotaiapp.model.HealthModule
import com.example.healthpilotaiapp.model.ModuleType

// 方案生成仓库，后续可接入云端或本地知识图谱
object HealthPlanRepository {
    fun generatePlan(module: HealthModule): OperationResult<String> {
        return try {
            val plan = when (module.type) {
                ModuleType.DIET -> "今日饮食方案：三餐能量比例3:4:3，增加高纤维蔬菜"
                ModuleType.EXERCISE -> "今日运动方案：热身8分钟+力量训练20分钟+拉伸6分钟"
                ModuleType.SLEEP -> "今晚睡眠方案：22:30入睡，减少睡前蓝光刺激"
                ModuleType.INTERVENTION -> "主动干预方案：低盐饮食+午后轻量步行15分钟"
            }
            OperationResult.Success(plan)
        } catch (exception: Exception) {
            // 方案生成异常时返回失败，便于 UI 层提示
            OperationResult.Failure("方案生成失败", exception)
        }
    }
}
