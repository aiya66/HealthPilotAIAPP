package com.example.healthpilotaiapp.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.healthpilotaiapp.model.ModuleType
import java.time.LocalDate

data class HomeNavigationState(
    val selectedModuleType: ModuleType = ModuleType.DIET,
    val activeModuleType: ModuleType? = null,
    val inferenceResult: String = "尚未运行",
    val planResult: String = "请选择模块以生成方案"
)

class HomeViewModel : ViewModel() {
    var navState by mutableStateOf(HomeNavigationState())
        private set

    fun enterModule(moduleType: ModuleType) {
        navState = navState.copy(
            selectedModuleType = moduleType,
            activeModuleType = moduleType
        )
    }

    fun selectModule(moduleType: ModuleType) {
        navState = navState.copy(selectedModuleType = moduleType)
    }

    fun backToModuleList() {
        navState = navState.copy(activeModuleType = null)
    }

    fun updateInferenceResult(value: String) {
        navState = navState.copy(inferenceResult = value)
    }

    fun updatePlanResult(value: String) {
        navState = navState.copy(planResult = value)
    }

    var sleepDateInput by mutableStateOf(LocalDate.now().toString())
    var sleepHoursInput by mutableStateOf("7.5")
    var sleepQualityInput by mutableStateOf("80")
    var sleepWakeCountInput by mutableStateOf("1")
    var sleepLogStatus by mutableStateOf("未记录睡眠日志")
    val sleepRecords = mutableStateListOf<SleepLogRecord>()
    var sleepStressInput by mutableStateOf("50")
    var sleepScreenInput by mutableStateOf("60")
    var sleepLateCoffeeInput by mutableStateOf("否")
    var sleepEvalResult by mutableStateOf("未进行晚间评估")

    fun addSleepLog() {
        val hours = sleepHoursInput.toDoubleOrNull()
        val quality = sleepQualityInput.toIntOrNull()
        val wakeCount = sleepWakeCountInput.toIntOrNull()
        if (sleepDateInput.isBlank() || hours == null || quality == null || wakeCount == null) {
            sleepLogStatus = "请完整填写日志字段"
            return
        }
        sleepRecords.add(
            SleepLogRecord(
                date = sleepDateInput,
                durationHours = hours,
                quality = quality,
                wakeCount = wakeCount
            )
        )
        sleepLogStatus = "已记录${sleepDateInput}睡眠日志"
    }

    fun evaluateSleepEvening() {
        val stress = sleepStressInput.toIntOrNull()
        val screenMinutes = sleepScreenInput.toIntOrNull()
        if (stress == null || screenMinutes == null) {
            sleepEvalResult = "请填写有效的压力与屏幕时长"
            return
        }
        val risk = (if (stress > 70) 1 else 0) +
            (if (screenMinutes > 90) 1 else 0) +
            (if (sleepLateCoffeeInput == "是") 1 else 0)
        sleepEvalResult = when (risk) {
            0 -> "风险低：建议按时入睡，保持当前节律"
            1 -> "风险中：建议睡前30分钟停止用屏并进行放松呼吸"
            else -> "风险高：建议提前1小时进入睡前流程，避免咖啡因"
        }
    }
}
