package com.example.healthpilotaiapp

import com.example.healthpilotaiapp.algorithm.LocalInferenceEngine
import com.example.healthpilotaiapp.core.OperationResult
import com.example.healthpilotaiapp.data.CloudApiClient
import com.example.healthpilotaiapp.data.HealthPlanRepository
import com.example.healthpilotaiapp.model.ModuleCatalog
import com.example.healthpilotaiapp.model.ModuleClosureMetrics
import com.example.healthpilotaiapp.model.ModuleType
import com.example.healthpilotaiapp.model.ModuleWorkflowEngine
import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModuleLogicTest {
    @Test
    fun moduleCatalog_isNotEmpty() {
        // 模块清单应包含四大核心模块
        assertTrue(ModuleCatalog.all().isNotEmpty())
    }

    @Test
    fun planRepository_returnsPlanForEachModule() {
        ModuleCatalog.all().forEach { module ->
            // 方案生成应返回有效文本
            val result = HealthPlanRepository.generatePlan(module)
            assertTrue(result is OperationResult.Success && result.data.isNotBlank())
        }
    }

    @Test
    fun inferenceEngine_returnsResultForEachModule() {
        ModuleCatalog.all().forEach { module ->
            // 推理结果应返回有效摘要
            val result = LocalInferenceEngine.runForModule(module)
            assertTrue(result is OperationResult.Success && result.data.summary.isNotBlank())
        }
    }

    @Test
    fun cloudClient_validatesBaseUrl() {
        assertTrue(CloudApiClient.isLikelyValidBaseUrl("https://example.com/api/v1"))
        assertFalse(CloudApiClient.isLikelyValidBaseUrl("ftp://example.com"))
        assertFalse(CloudApiClient.isLikelyValidBaseUrl("abc"))
    }

    @Test
    fun cloudClient_calculatesSuccessRate() {
        assertEquals(0, CloudApiClient.calculateSuccessRate(0, 0))
        assertEquals(75, CloudApiClient.calculateSuccessRate(3, 1))
        assertEquals(40, CloudApiClient.calculateSuccessRate(2, 3))
    }

    @Test
    fun workflowEngine_scoresDietClosure() {
        val dietModule = ModuleCatalog.all().first { it.type == ModuleType.DIET }
        val progress = ModuleWorkflowEngine.evaluate(
            dietModule,
            ModuleClosureMetrics(
                dietMealCount = 7,
                dietTotalCalories = 1800
            )
        )
        assertEquals(100, progress.completionPercent)
        assertTrue(progress.criteriaCompletion.all { it })
    }

    @Test
    fun workflowEngine_scoresInterventionClosure() {
        val interventionModule = ModuleCatalog.all().first { it.type == ModuleType.INTERVENTION }
        val progress = ModuleWorkflowEngine.evaluate(
            interventionModule,
            ModuleClosureMetrics(
                interventionRiskLevel = "中风险",
                interventionFollowCount = 2,
                interventionAverageAdherence = 80
            )
        )
        assertEquals(66, progress.completionPercent)
        assertEquals(listOf(true, true, false), progress.criteriaCompletion)
    }
}
