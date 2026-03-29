package com.example.healthpilotaiapp.model

// 模块类型定义，便于与算法层/硬件层做映射
enum class ModuleType {
    DIET,
    EXERCISE,
    SLEEP,
    INTERVENTION
}

// 模块展示与业务配置模型
data class HealthModule(
    val type: ModuleType,
    val title: String,
    val subtitle: String,
    val actions: List<String>,
    val workflow: ModuleWorkflow
)

data class ModuleWorkflow(
    val goal: String,
    val input: String,
    val analyze: String,
    val action: String,
    val record: String,
    val review: String,
    val doneCriteria: List<String>
)

data class ModuleClosureMetrics(
    val dietMealCount: Int = 0,
    val dietTotalCalories: Int = 0,
    val exerciseWeeklyCount: Int = 0,
    val exerciseAverageMinutes: Int = 0,
    val sleepRecordCount: Int = 0,
    val sleepAverageHours: Double = 0.0,
    val sleepAverageQuality: Int = 0,
    val interventionRiskLevel: String = "未评估",
    val interventionFollowCount: Int = 0,
    val interventionAverageAdherence: Int = 0
)

data class ModuleWorkflowProgress(
    val completionPercent: Int,
    val criteriaCompletion: List<Boolean>
)

object ModuleWorkflowEngine {
    fun evaluate(module: HealthModule, metrics: ModuleClosureMetrics): ModuleWorkflowProgress {
        val criteriaCompletion = when (module.type) {
            ModuleType.DIET -> listOf(
                metrics.dietMealCount >= 3,
                metrics.dietTotalCalories in 1300..2200,
                metrics.dietMealCount >= 7
            )

            ModuleType.EXERCISE -> listOf(
                metrics.exerciseWeeklyCount >= 1,
                metrics.exerciseAverageMinutes >= 20,
                metrics.exerciseWeeklyCount >= 3
            )

            ModuleType.SLEEP -> listOf(
                metrics.sleepRecordCount >= 3,
                metrics.sleepAverageHours in 6.5..8.5,
                metrics.sleepAverageQuality >= 75
            )

            ModuleType.INTERVENTION -> listOf(
                metrics.interventionRiskLevel != "未评估",
                metrics.interventionAverageAdherence >= 75,
                metrics.interventionFollowCount >= 3
            )
        }
        val completed = criteriaCompletion.count { it }
        val completionPercent = if (criteriaCompletion.isEmpty()) 0 else completed * 100 / criteriaCompletion.size
        return ModuleWorkflowProgress(
            completionPercent = completionPercent,
            criteriaCompletion = criteriaCompletion
        )
    }
}

// 模块清单统一维护，避免散落在 UI 中
object ModuleCatalog {
    fun all(): List<HealthModule> {
        return listOf(
            HealthModule(
                type = ModuleType.DIET,
                title = "AI饮食管家",
                subtitle = "食物识别与营养估算",
                actions = listOf("拍照识别", "营养分析", "能量摄入统计"),
                workflow = ModuleWorkflow(
                    goal = "控制每日能量与营养结构，形成可持续饮食习惯",
                    input = "上传餐食图片或填写餐食文本",
                    analyze = "识别食物、估算能量并输出营养结构",
                    action = "给出当日三餐与加餐调整建议",
                    record = "保存每餐记录并汇总日摄入",
                    review = "按周回顾超标项与改善项",
                    doneCriteria = listOf(
                        "今日三餐均有记录",
                        "当日能量偏差在目标范围内",
                        "完成一次周回顾"
                    )
                )
            ),
            HealthModule(
                type = ModuleType.EXERCISE,
                title = "AI运动指导",
                subtitle = "姿态检测与动作纠正",
                actions = listOf("姿态检测", "动作评分", "训练建议"),
                workflow = ModuleWorkflow(
                    goal = "提升动作质量并稳定完成训练计划",
                    input = "选择训练动作并开启检测",
                    analyze = "输出动作评分与关键错误点",
                    action = "给出当次纠正建议与下次训练计划",
                    record = "保存训练时长、评分与完成度",
                    review = "按周复盘动作评分趋势",
                    doneCriteria = listOf(
                        "完成当日训练计划",
                        "关键动作评分达到目标值",
                        "形成连续训练记录"
                    )
                )
            ),
            HealthModule(
                type = ModuleType.SLEEP,
                title = "睡眠健康管理",
                subtitle = "睡眠质量分析",
                actions = listOf("入睡监测", "睡眠结构分析", "作息建议"),
                workflow = ModuleWorkflow(
                    goal = "建立稳定作息并提高深睡比例",
                    input = "记录入睡起床时间与夜间状态",
                    analyze = "计算睡眠时长、结构与波动",
                    action = "给出睡前行为与作息调整建议",
                    record = "沉淀每日睡眠评分与影响因素",
                    review = "按周复盘睡眠规律与干预效果",
                    doneCriteria = listOf(
                        "连续记录睡眠数据",
                        "入睡时间稳定在目标窗口",
                        "睡眠评分持续改善"
                    )
                )
            ),
            HealthModule(
                type = ModuleType.INTERVENTION,
                title = "主动健康干预",
                subtitle = "风险识别与个性化方案",
                actions = listOf("风险评估", "干预建议", "每日计划"),
                workflow = ModuleWorkflow(
                    goal = "降低健康风险并形成可执行干预计划",
                    input = "汇总饮食、运动、睡眠与基础指标",
                    analyze = "识别风险等级与主要触发因素",
                    action = "生成每日干预任务与提醒策略",
                    record = "追踪任务完成率与体感反馈",
                    review = "按周评估风险变化并迭代计划",
                    doneCriteria = listOf(
                        "完成风险评估",
                        "每日任务完成率达到目标值",
                        "风险等级出现下降趋势"
                    )
                )
            )
        )
    }
}
