package com.example.healthpilotaiapp.ui.home

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import android.graphics.Bitmap
import com.example.healthpilotaiapp.algorithm.LocalInferenceEngine
import com.example.healthpilotaiapp.core.OperationResult
import com.example.healthpilotaiapp.data.CloudApiClient
import com.example.healthpilotaiapp.data.EncryptedPrefsStorage
import com.example.healthpilotaiapp.data.HealthPlanRepository
import com.example.healthpilotaiapp.data.HealthRecordRepository
import com.example.healthpilotaiapp.hardware.HardwareCapabilityChecker
import com.example.healthpilotaiapp.hardware.HardwareTestResult
import com.example.healthpilotaiapp.hardware.HardwareTestRunner
import com.example.healthpilotaiapp.model.HealthModule
import com.example.healthpilotaiapp.model.ModuleClosureMetrics
import com.example.healthpilotaiapp.model.ModuleWorkflow
import com.example.healthpilotaiapp.model.ModuleCatalog
import com.example.healthpilotaiapp.model.ModuleWorkflowEngine
import com.example.healthpilotaiapp.model.ModuleWorkflowProgress
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthPilotHome() {
    val homeViewModel: HomeViewModel = viewModel()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val recordRepository = remember(context) { HealthRecordRepository(context) }
    val modules = remember { ModuleCatalog.all() }
    val navState = homeViewModel.navState
    val selectedModule = modules.firstOrNull { it.type == navState.selectedModuleType } ?: modules.first()
    val activeModule = modules.firstOrNull { it.type == navState.activeModuleType }
    var hardwareStatus by remember { mutableStateOf("未检测") }
    var hardwareDetails by remember { mutableStateOf<HardwareTestResult?>(null) }
    var roomStatus by remember { mutableStateOf("未写入") }
    var roomLatest by remember { mutableStateOf("") }
    var baseUrl by remember { mutableStateOf("http://10.0.2.2:8000/api/v1") }
    var cloudUsername by remember { mutableStateOf("demo") }
    var cloudPassword by remember { mutableStateOf("demo1234") }
    var cloudToken by remember { mutableStateOf("") }
    var cloudStatus by remember { mutableStateOf("未联调") }
    var cloudHealthStatus by remember { mutableStateOf("未检测连通性") }
    var cloudAvgLatencyMs by remember { mutableStateOf(0L) }
    var cloudSuccessCount by remember { mutableStateOf(0) }
    var cloudFailureCount by remember { mutableStateOf(0) }
    var backupStatus by remember { mutableStateOf("") }
    var kgKeyword by remember { mutableStateOf("燕麦") }
    var kgStatus by remember { mutableStateOf("") }
    var visionImageUrl by remember { mutableStateOf("https://images.unsplash.com/photo-1490645935967-10de6ba17061") }
    var visionQuestion by remember { mutableStateOf("请识别食物并给出健康建议") }
    var visionStatus by remember { mutableStateOf("") }
    var capturedDietPhoto by remember { mutableStateOf<Bitmap?>(null) }
    var pendingDietCapture by remember { mutableStateOf(false) }
    val cloudRequestLogs = remember { mutableStateListOf<String>() }
    var dietMealType by remember { mutableStateOf("早餐") }
    var dietFoodName by remember { mutableStateOf("") }
    var dietCaloriesInput by remember { mutableStateOf("") }
    var dietProteinInput by remember { mutableStateOf("") }
    var dietCarbInput by remember { mutableStateOf("") }
    var dietFatInput by remember { mutableStateOf("") }
    var dietStatus by remember { mutableStateOf("未记录") }
    val dietRecords = remember { mutableStateListOf<DietMealRecord>() }
    var exerciseGoalType by remember { mutableStateOf("减脂") }
    var exerciseMinutesInput by remember { mutableStateOf("30") }
    var exerciseDaysInput by remember { mutableStateOf("4") }
    var exercisePlanText by remember { mutableStateOf("未生成训练计划") }
    var exerciseActionName by remember { mutableStateOf("") }
    var exerciseAccuracyInput by remember { mutableStateOf("") }
    var exerciseStabilityInput by remember { mutableStateOf("") }
    var exerciseBreathInput by remember { mutableStateOf("") }
    var exerciseFeedbackText by remember { mutableStateOf("未进行动作反馈评估") }
    var exerciseWeekStatus by remember { mutableStateOf("本周尚未记录训练") }
    val exerciseWeekRecords = remember { mutableStateListOf<ExerciseDayRecord>() }
    var interventionSbpInput by remember { mutableStateOf("128") }
    var interventionDbpInput by remember { mutableStateOf("82") }
    var interventionGlucoseInput by remember { mutableStateOf("6.2") }
    var interventionBmiInput by remember { mutableStateOf("24.5") }
    var interventionMoodInput by remember { mutableStateOf("72") }
    var interventionRiskLevel by remember { mutableStateOf("未评估") }
    var interventionRiskSummary by remember { mutableStateOf("请先完成风险分层") }
    var interventionPlanType by remember { mutableStateOf("生活方式") }
    var interventionDurationInput by remember { mutableStateOf("14") }
    var interventionFrequencyInput by remember { mutableStateOf("每日1次") }
    var interventionPrescriptionText by remember { mutableStateOf("未编排处方") }
    var interventionFollowDayInput by remember { mutableStateOf("第1天") }
    var interventionAdherenceInput by remember { mutableStateOf("80") }
    var interventionSymptomInput by remember { mutableStateOf("") }
    var interventionFollowStatus by remember { mutableStateOf("未记录随访") }
    val interventionFollowRecords = remember { mutableStateListOf<InterventionFollowUpRecord>() }
    var securityActionInput by remember { mutableStateOf("生成干预处方") }
    var securityStatus by remember { mutableStateOf("未记录安全日志") }
    var securityIntegrity by remember { mutableStateOf("未校验") }
    val securityLogs = remember { mutableStateListOf<String>() }
    val secureStorage = remember(context) { EncryptedPrefsStorage(context) }
    val cloudClient = remember(baseUrl) { CloudApiClient(baseUrl) }
    val appendCloudLog: (String) -> Unit = { line ->
        cloudRequestLogs.add(0, "${System.currentTimeMillis()} $line")
        if (cloudRequestLogs.size > 8) {
            cloudRequestLogs.removeAt(cloudRequestLogs.lastIndex)
        }
    }
    val updateCloudMetric: (Long, Boolean) -> Unit = { latencyMs, success ->
        val total = cloudSuccessCount + cloudFailureCount
        cloudAvgLatencyMs = ((cloudAvgLatencyMs * total) + latencyMs) / (total + 1)
        if (success) {
            cloudSuccessCount += 1
        } else {
            cloudFailureCount += 1
        }
    }
    val dietCaptureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        capturedDietPhoto = bitmap
        pendingDietCapture = false
        visionStatus = if (bitmap == null) {
            "拍照未成功，请重试"
        } else {
            "拍照成功，已生成预览图，可继续填写图片地址进行云端识别"
        }
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val cameraGranted = result[android.Manifest.permission.CAMERA] == true
        val micGranted = result[android.Manifest.permission.RECORD_AUDIO] == true
        hardwareStatus = if (cameraGranted && micGranted) "权限已授予" else "权限未完整授予"
        if (cameraGranted && pendingDietCapture) {
            dietCaptureLauncher.launch(null)
        } else if (pendingDietCapture) {
            pendingDietCapture = false
            visionStatus = "未授予摄像头权限，无法拍照"
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = activeModule?.title ?: "HealthPilot AI",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (activeModule == null) "智能健康闭环平台" else "模块化健康管理",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (activeModule == null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    HomeHeroBanner(selectedModule.title)
                }
                item { SectionTitle("核心模块") }
                item {
                    Text(
                        text = "当前已选：${selectedModule.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                items(modules) { module ->
                    ModuleCard(
                        module = module,
                        isSelected = module.type == selectedModule.type,
                        onEnter = {
                            homeViewModel.selectModule(module.type)
                            homeViewModel.updateInferenceResult("尚未运行")
                            homeViewModel.updatePlanResult(resolvePlanResult(module))
                            homeViewModel.enterModule(module.type)
                        }
                    )
                }
            }
        } else {
            val module = activeModule ?: selectedModule
            val sleepAverageHours = if (homeViewModel.sleepRecords.isNotEmpty()) {
                homeViewModel.sleepRecords.map { it.durationHours }.average()
            } else {
                0.0
            }
            val sleepAverageQuality = if (homeViewModel.sleepRecords.isNotEmpty()) {
                homeViewModel.sleepRecords.map { it.quality }.average().toInt()
            } else {
                0
            }
            val exerciseAverageMinutes = if (exerciseWeekRecords.isNotEmpty()) {
                exerciseWeekRecords.map { it.minutes }.average().toInt()
            } else {
                0
            }
            val interventionAverageAdherence = if (interventionFollowRecords.isNotEmpty()) {
                interventionFollowRecords.map { it.adherence }.average().toInt()
            } else {
                0
            }
            val closureMetrics = ModuleClosureMetrics(
                dietMealCount = dietRecords.size,
                dietTotalCalories = dietRecords.sumOf { it.calories },
                exerciseWeeklyCount = exerciseWeekRecords.size,
                exerciseAverageMinutes = exerciseAverageMinutes,
                sleepRecordCount = homeViewModel.sleepRecords.size,
                sleepAverageHours = sleepAverageHours,
                sleepAverageQuality = sleepAverageQuality,
                interventionRiskLevel = interventionRiskLevel,
                interventionFollowCount = interventionFollowRecords.size,
                interventionAverageAdherence = interventionAverageAdherence
            )
            val workflowProgress = ModuleWorkflowEngine.evaluate(module, closureMetrics)
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    TextButton(
                        onClick = { homeViewModel.backToModuleList() },
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Text("返回模块列表")
                    }
                }
                item {
                    Text(
                        text = module.subtitle,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                item {
                    SectionTitle("模块闭环")
                    ModuleWorkflowPanel(module.workflow, workflowProgress)
                }
                item {
                    InferencePanel(
                        selectedModule = module,
                        inferenceResult = navState.inferenceResult,
                        onRun = {
                            homeViewModel.updateInferenceResult(resolveInferenceResult(context, module))
                        }
                    )
                }
                when (module.type) {
                    com.example.healthpilotaiapp.model.ModuleType.DIET -> {
                        item {
                            SectionTitle("拍照识别流程")
                            DietCapturePanel(
                                imageUrl = visionImageUrl,
                                question = visionQuestion,
                                result = visionStatus,
                                capturedPhoto = capturedDietPhoto,
                                onImageUrlChange = { visionImageUrl = it },
                                onQuestionChange = { visionQuestion = it },
                                onTakePhoto = {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        android.Manifest.permission.CAMERA
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        dietCaptureLauncher.launch(null)
                                    } else {
                                        pendingDietCapture = true
                                        permissionLauncher.launch(
                                            arrayOf(
                                                android.Manifest.permission.CAMERA,
                                                android.Manifest.permission.RECORD_AUDIO
                                            )
                                        )
                                    }
                                },
                                onAnalyze = {
                                    if (cloudToken.isBlank()) {
                                        cloudStatus = "请先完成登录"
                                    } else if (visionImageUrl.isBlank()) {
                                        visionStatus = "请填写图片地址"
                                    } else {
                                        coroutineScope.launch {
                                            when (val result = cloudClient.analyzeVision(
                                                token = cloudToken,
                                                module = module.type.name,
                                                imageUrl = visionImageUrl,
                                                question = visionQuestion
                                            )) {
                                                is OperationResult.Success -> {
                                                    visionStatus =
                                                        "来源:${result.data.provider} 置信度:${result.data.confidence}% ${result.data.summary}"
                                                }
                                                is OperationResult.Failure -> visionStatus = result.message
                                            }
                                        }
                                    }
                                }
                            )
                        }
                        item {
                            SectionTitle("营养录入")
                            DietMealEntryPanel(
                                mealType = dietMealType,
                                foodName = dietFoodName,
                                caloriesInput = dietCaloriesInput,
                                proteinInput = dietProteinInput,
                                carbInput = dietCarbInput,
                                fatInput = dietFatInput,
                                status = dietStatus,
                                onMealTypeChange = { dietMealType = it },
                                onFoodNameChange = { dietFoodName = it },
                                onCaloriesChange = { dietCaloriesInput = it },
                                onProteinChange = { dietProteinInput = it },
                                onCarbChange = { dietCarbInput = it },
                                onFatChange = { dietFatInput = it },
                                onAdd = {
                                    val calories = dietCaloriesInput.toIntOrNull()
                                    val protein = dietProteinInput.toIntOrNull()
                                    val carb = dietCarbInput.toIntOrNull()
                                    val fat = dietFatInput.toIntOrNull()
                                    if (dietFoodName.isBlank() || calories == null || protein == null || carb == null || fat == null) {
                                        dietStatus = "请完整填写食物与营养数值"
                                    } else {
                                        dietRecords.add(
                                            DietMealRecord(
                                                mealType = dietMealType,
                                                foodName = dietFoodName,
                                                calories = calories,
                                                protein = protein,
                                                carb = carb,
                                                fat = fat
                                            )
                                        )
                                        dietFoodName = ""
                                        dietCaloriesInput = ""
                                        dietProteinInput = ""
                                        dietCarbInput = ""
                                        dietFatInput = ""
                                        dietStatus = "已记录${dietMealType}：$dietFoodName"
                                    }
                                }
                            )
                        }
                        item {
                            SectionTitle("营养统计卡片")
                            DietNutritionStatsPanel(records = dietRecords)
                        }
                        item {
                            SectionTitle("日闭环进度")
                            DietDailyClosurePanel(records = dietRecords)
                        }
                        item {
                            SectionTitle("饮食云端联调")
                            CloudSyncPanel(
                                baseUrl = baseUrl,
                                username = cloudUsername,
                                password = cloudPassword,
                                token = cloudToken,
                                status = cloudStatus,
                                backupStatus = backupStatus,
                                kgKeyword = kgKeyword,
                                kgStatus = kgStatus,
                                visionImageUrl = visionImageUrl,
                                visionQuestion = visionQuestion,
                                visionStatus = visionStatus,
                                healthStatus = cloudHealthStatus,
                                requestLogs = cloudRequestLogs,
                                avgLatencyMs = cloudAvgLatencyMs,
                                successRate = CloudApiClient.calculateSuccessRate(cloudSuccessCount, cloudFailureCount),
                                onBaseUrlChange = { baseUrl = it },
                                onUsernameChange = { cloudUsername = it },
                                onPasswordChange = { cloudPassword = it },
                                onKgKeywordChange = { kgKeyword = it },
                                onVisionImageUrlChange = { visionImageUrl = it },
                                onVisionQuestionChange = { visionQuestion = it },
                                onHealthCheck = {
                                    if (!CloudApiClient.isLikelyValidBaseUrl(baseUrl)) {
                                        cloudHealthStatus = "云端地址无效"
                                        appendCloudLog("健康检查阻断-地址无效")
                                    } else {
                                        coroutineScope.launch {
                                            val startAt = System.currentTimeMillis()
                                            when (val result = cloudClient.checkHealth()) {
                                                is OperationResult.Success -> {
                                                    cloudHealthStatus = "连通正常 HTTP ${result.data.statusCode}"
                                                    appendCloudLog("健康检查成功")
                                                    updateCloudMetric(System.currentTimeMillis() - startAt, true)
                                                }
                                                is OperationResult.Failure -> {
                                                    cloudHealthStatus = result.message
                                                    appendCloudLog("健康检查失败")
                                                    updateCloudMetric(System.currentTimeMillis() - startAt, false)
                                                }
                                            }
                                        }
                                    }
                                },
                                onRegister = {
                                    coroutineScope.launch {
                                        val startAt = System.currentTimeMillis()
                                        when (val result = cloudClient.register(cloudUsername, cloudPassword)) {
                                            is OperationResult.Success -> {
                                                cloudToken = result.data.token
                                                cloudStatus = "注册成功"
                                                appendCloudLog("注册成功")
                                                updateCloudMetric(System.currentTimeMillis() - startAt, true)
                                            }
                                            is OperationResult.Failure -> {
                                                cloudStatus = result.message
                                                appendCloudLog("注册失败")
                                                updateCloudMetric(System.currentTimeMillis() - startAt, false)
                                            }
                                        }
                                    }
                                },
                                onLogin = {
                                    coroutineScope.launch {
                                        val startAt = System.currentTimeMillis()
                                        when (val result = cloudClient.login(cloudUsername, cloudPassword)) {
                                            is OperationResult.Success -> {
                                                cloudToken = result.data.token
                                                cloudStatus = "登录成功"
                                                appendCloudLog("登录成功")
                                                updateCloudMetric(System.currentTimeMillis() - startAt, true)
                                            }
                                            is OperationResult.Failure -> {
                                                cloudStatus = result.message
                                                appendCloudLog("登录失败")
                                                updateCloudMetric(System.currentTimeMillis() - startAt, false)
                                            }
                                        }
                                    }
                                },
                                onSync = {
                                    if (cloudToken.isBlank()) {
                                        cloudStatus = "请先完成登录"
                                        appendCloudLog("同步阻断-未登录")
                                    } else {
                                        coroutineScope.launch {
                                            val startAt = System.currentTimeMillis()
                                            val payload = mapOf(
                                                "summary" to "${module.title}同步记录",
                                                "score" to navState.inferenceResult,
                                                "phone" to "13800000000",
                                                "timestamp" to System.currentTimeMillis()
                                            )
                                            when (val result = cloudClient.syncData(
                                                token = cloudToken,
                                                module = module.type.name,
                                                payload = payload
                                            )) {
                                                is OperationResult.Success -> {
                                                    cloudStatus = "同步成功，记录ID:${result.data.recordId}"
                                                    appendCloudLog("同步成功")
                                                    updateCloudMetric(System.currentTimeMillis() - startAt, true)
                                                }
                                                is OperationResult.Failure -> {
                                                    cloudStatus = result.message
                                                    appendCloudLog("同步失败")
                                                    updateCloudMetric(System.currentTimeMillis() - startAt, false)
                                                }
                                            }
                                        }
                                    }
                                },
                                onBackup = {
                                    if (cloudToken.isBlank()) {
                                        cloudStatus = "请先完成登录"
                                        appendCloudLog("备份阻断-未登录")
                                    } else {
                                        coroutineScope.launch {
                                            val startAt = System.currentTimeMillis()
                                            when (val result = cloudClient.backupData(cloudToken)) {
                                                is OperationResult.Success -> {
                                                    backupStatus = "备份记录数:${result.data.count}"
                                                    appendCloudLog("备份成功")
                                                    updateCloudMetric(System.currentTimeMillis() - startAt, true)
                                                }
                                                is OperationResult.Failure -> {
                                                    backupStatus = result.message
                                                    appendCloudLog("备份失败")
                                                    updateCloudMetric(System.currentTimeMillis() - startAt, false)
                                                }
                                            }
                                        }
                                    }
                                },
                                onQueryKg = {
                                    if (cloudToken.isBlank()) {
                                        cloudStatus = "请先完成登录"
                                        appendCloudLog("知识图谱查询阻断-未登录")
                                    } else {
                                        coroutineScope.launch {
                                            val startAt = System.currentTimeMillis()
                                            when (val result = cloudClient.queryKg(cloudToken, kgKeyword)) {
                                                is OperationResult.Success -> {
                                                    kgStatus = "命中结果数:${result.data.count}"
                                                    appendCloudLog("知识图谱查询成功")
                                                    updateCloudMetric(System.currentTimeMillis() - startAt, true)
                                                }
                                                is OperationResult.Failure -> {
                                                    kgStatus = result.message
                                                    appendCloudLog("知识图谱查询失败")
                                                    updateCloudMetric(System.currentTimeMillis() - startAt, false)
                                                }
                                            }
                                        }
                                    }
                                },
                                onAnalyzeVision = {
                                    if (cloudToken.isBlank()) {
                                        cloudStatus = "请先完成登录"
                                        appendCloudLog("多模态识别阻断-未登录")
                                    } else if (visionImageUrl.isBlank()) {
                                        visionStatus = "请填写图片地址"
                                        appendCloudLog("多模态识别阻断-缺少图片")
                                    } else {
                                        coroutineScope.launch {
                                            val startAt = System.currentTimeMillis()
                                            when (val result = cloudClient.analyzeVision(
                                                token = cloudToken,
                                                module = module.type.name,
                                                imageUrl = visionImageUrl,
                                                question = visionQuestion
                                            )) {
                                                is OperationResult.Success -> {
                                                    visionStatus =
                                                        "来源:${result.data.provider} 置信度:${result.data.confidence}% ${result.data.summary}"
                                                    appendCloudLog("多模态识别成功")
                                                    updateCloudMetric(System.currentTimeMillis() - startAt, true)
                                                }
                                                is OperationResult.Failure -> {
                                                    visionStatus = result.message
                                                    appendCloudLog("多模态识别失败")
                                                    updateCloudMetric(System.currentTimeMillis() - startAt, false)
                                                }
                                            }
                                        }
                                    }
                                }
                            )
                        }
                        item {
                            SectionTitle("个性化方案")
                            PlanPanel(navState.planResult)
                        }
                    }
                    com.example.healthpilotaiapp.model.ModuleType.EXERCISE -> {
                        item {
                            SectionTitle("训练计划")
                            ExerciseTrainingPlanPanel(
                                goalType = exerciseGoalType,
                                minutesInput = exerciseMinutesInput,
                                daysInput = exerciseDaysInput,
                                planText = exercisePlanText,
                                onGoalTypeChange = { exerciseGoalType = it },
                                onMinutesChange = { exerciseMinutesInput = it },
                                onDaysChange = { exerciseDaysInput = it },
                                onGenerate = {
                                    val minutes = exerciseMinutesInput.toIntOrNull()
                                    val days = exerciseDaysInput.toIntOrNull()
                                    if (minutes == null || days == null || minutes <= 0 || days <= 0) {
                                        exercisePlanText = "请输入有效的训练时长与天数"
                                    } else {
                                        val weeklyMinutes = minutes * days
                                        val focus = when (exerciseGoalType) {
                                            "减脂" -> "优先中高强度有氧 + 核心训练"
                                            "增肌" -> "优先抗阻训练 + 渐进超负荷"
                                            else -> "优先灵活性与心肺混合训练"
                                        }
                                        exercisePlanText =
                                            "目标：$exerciseGoalType；每次${minutes}分钟，每周${days}天，总量${weeklyMinutes}分钟。建议：$focus"
                                    }
                                }
                            )
                        }
                        item {
                            SectionTitle("动作反馈")
                            ExerciseActionFeedbackPanel(
                                actionName = exerciseActionName,
                                accuracyInput = exerciseAccuracyInput,
                                stabilityInput = exerciseStabilityInput,
                                breathInput = exerciseBreathInput,
                                feedbackText = exerciseFeedbackText,
                                onActionNameChange = { exerciseActionName = it },
                                onAccuracyChange = { exerciseAccuracyInput = it },
                                onStabilityChange = { exerciseStabilityInput = it },
                                onBreathChange = { exerciseBreathInput = it },
                                onEvaluate = {
                                    val accuracy = exerciseAccuracyInput.toIntOrNull()
                                    val stability = exerciseStabilityInput.toIntOrNull()
                                    val breath = exerciseBreathInput.toIntOrNull()
                                    if (exerciseActionName.isBlank() || accuracy == null || stability == null || breath == null) {
                                        exerciseFeedbackText = "请填写动作名称与三项评分"
                                    } else {
                                        val score = (accuracy + stability + breath) / 3
                                        val level = when {
                                            score >= 85 -> "优秀"
                                            score >= 70 -> "良好"
                                            score >= 55 -> "合格"
                                            else -> "需改进"
                                        }
                                        val suggestion = when {
                                            accuracy < 70 -> "动作轨迹偏差较大，建议先降速并对照示范"
                                            stability < 70 -> "核心稳定性不足，建议减少负重并强化核心激活"
                                            breath < 70 -> "呼吸节律不稳，建议用2吸2呼节奏"
                                            else -> "可以逐步提高训练强度"
                                        }
                                        exerciseFeedbackText = "${exerciseActionName}评分：$score（$level）。建议：$suggestion"
                                    }
                                }
                            )
                        }
                        item {
                            SectionTitle("周进度")
                            ExerciseWeeklyProgressPanel(
                                records = exerciseWeekRecords,
                                status = exerciseWeekStatus,
                                onCompleteToday = {
                                    val minutes = exerciseMinutesInput.toIntOrNull() ?: 30
                                    val dayLabel = java.time.LocalDate.now().dayOfWeek.name
                                    exerciseWeekRecords.add(
                                        ExerciseDayRecord(
                                            day = dayLabel,
                                            minutes = minutes,
                                            goalType = exerciseGoalType
                                        )
                                    )
                                    val totalMinutes = exerciseWeekRecords.sumOf { it.minutes }
                                    exerciseWeekStatus = "本周已训练${exerciseWeekRecords.size}次，总计${totalMinutes}分钟"
                                }
                            )
                        }
                        item {
                            SectionTitle("运动传感器测试")
                            HardwareTestPanel(
                                hardwareStatus = hardwareStatus,
                                hardwareDetails = hardwareDetails,
                                onRequestPermission = {
                                    permissionLauncher.launch(
                                        arrayOf(
                                            android.Manifest.permission.CAMERA,
                                            android.Manifest.permission.RECORD_AUDIO
                                        )
                                    )
                                },
                                onRunTest = {
                                    when (val result = HardwareTestRunner.run(context)) {
                                        is OperationResult.Success -> {
                                            hardwareDetails = result.data
                                            hardwareStatus = "检测完成"
                                        }
                                        is OperationResult.Failure -> {
                                            hardwareDetails = null
                                            hardwareStatus = result.message
                                        }
                                    }
                                }
                            )
                        }
                        item {
                            SectionTitle("训练记录")
                            RoomStoragePanel(
                                roomStatus = roomStatus,
                                latestRecord = roomLatest,
                                onSave = {
                                    coroutineScope.launch {
                                        when (val result = recordRepository.saveSampleRecord(module)) {
                                            is OperationResult.Success -> roomStatus = "已写入示例记录"
                                            is OperationResult.Failure -> roomStatus = result.message
                                        }
                                    }
                                },
                                onRead = {
                                    coroutineScope.launch {
                                        when (val result = recordRepository.latestSummary()) {
                                            is OperationResult.Success -> {
                                                roomLatest = result.data
                                                roomStatus = "已读取最新记录"
                                            }
                                            is OperationResult.Failure -> {
                                                roomLatest = ""
                                                roomStatus = result.message
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }
                    com.example.healthpilotaiapp.model.ModuleType.SLEEP -> {
                        item {
                            SectionTitle("睡眠日志")
                            SleepLogPanel(
                                dateInput = homeViewModel.sleepDateInput,
                                hoursInput = homeViewModel.sleepHoursInput,
                                qualityInput = homeViewModel.sleepQualityInput,
                                wakeCountInput = homeViewModel.sleepWakeCountInput,
                                status = homeViewModel.sleepLogStatus,
                                onDateChange = { homeViewModel.sleepDateInput = it },
                                onHoursChange = { homeViewModel.sleepHoursInput = it },
                                onQualityChange = { homeViewModel.sleepQualityInput = it },
                                onWakeCountChange = { homeViewModel.sleepWakeCountInput = it },
                                onAddLog = { homeViewModel.addSleepLog() }
                            )
                        }
                        item {
                            SectionTitle("晚间评估")
                            SleepEveningAssessmentPanel(
                                stressInput = homeViewModel.sleepStressInput,
                                screenMinutesInput = homeViewModel.sleepScreenInput,
                                lateCoffeeInput = homeViewModel.sleepLateCoffeeInput,
                                result = homeViewModel.sleepEvalResult,
                                onStressChange = { homeViewModel.sleepStressInput = it },
                                onScreenMinutesChange = { homeViewModel.sleepScreenInput = it },
                                onLateCoffeeChange = { homeViewModel.sleepLateCoffeeInput = it },
                                onEvaluate = { homeViewModel.evaluateSleepEvening() }
                            )
                        }
                        item {
                            SectionTitle("周期趋势")
                            SleepTrendPanel(records = homeViewModel.sleepRecords)
                        }
                        item {
                            SectionTitle("睡眠监测")
                            HardwareTestPanel(
                                hardwareStatus = hardwareStatus,
                                hardwareDetails = hardwareDetails,
                                onRequestPermission = {
                                    permissionLauncher.launch(
                                        arrayOf(
                                            android.Manifest.permission.CAMERA,
                                            android.Manifest.permission.RECORD_AUDIO
                                        )
                                    )
                                },
                                onRunTest = {
                                    when (val result = HardwareTestRunner.run(context)) {
                                        is OperationResult.Success -> {
                                            hardwareDetails = result.data
                                            hardwareStatus = "检测完成"
                                        }
                                        is OperationResult.Failure -> {
                                            hardwareDetails = null
                                            hardwareStatus = result.message
                                        }
                                    }
                                }
                            )
                        }
                        item {
                            SectionTitle("睡眠建议")
                            PlanPanel(navState.planResult)
                        }
                    }
                    com.example.healthpilotaiapp.model.ModuleType.INTERVENTION -> {
                        item {
                            SectionTitle("风险分层")
                            InterventionRiskStratificationPanel(
                                sbpInput = interventionSbpInput,
                                dbpInput = interventionDbpInput,
                                glucoseInput = interventionGlucoseInput,
                                bmiInput = interventionBmiInput,
                                moodInput = interventionMoodInput,
                                riskLevel = interventionRiskLevel,
                                summary = interventionRiskSummary,
                                onSbpChange = { interventionSbpInput = it },
                                onDbpChange = { interventionDbpInput = it },
                                onGlucoseChange = { interventionGlucoseInput = it },
                                onBmiChange = { interventionBmiInput = it },
                                onMoodChange = { interventionMoodInput = it },
                                onEvaluate = {
                                    val sbp = interventionSbpInput.toIntOrNull()
                                    val dbp = interventionDbpInput.toIntOrNull()
                                    val glucose = interventionGlucoseInput.toDoubleOrNull()
                                    val bmi = interventionBmiInput.toDoubleOrNull()
                                    val mood = interventionMoodInput.toIntOrNull()
                                    if (sbp == null || dbp == null || glucose == null || bmi == null || mood == null) {
                                        interventionRiskLevel = "数据异常"
                                        interventionRiskSummary = "请完整填写风险分层指标"
                                    } else {
                                        val score = (if (sbp >= 140 || dbp >= 90) 2 else if (sbp >= 130 || dbp >= 85) 1 else 0) +
                                            (if (glucose >= 7.0) 2 else if (glucose >= 6.1) 1 else 0) +
                                            (if (bmi >= 28.0) 2 else if (bmi >= 24.0) 1 else 0) +
                                            (if (mood < 50) 1 else 0)
                                        when {
                                            score >= 5 -> {
                                                interventionRiskLevel = "高风险"
                                                interventionRiskSummary = "建议高频随访（每2-3天）+ 云端同步重点指标"
                                            }
                                            score >= 3 -> {
                                                interventionRiskLevel = "中风险"
                                                interventionRiskSummary = "建议每周随访2次，优先执行处方依从性管理"
                                            }
                                            else -> {
                                                interventionRiskLevel = "低风险"
                                                interventionRiskSummary = "建议每周随访1次，维持当前干预节奏"
                                            }
                                        }
                                    }
                                }
                            )
                        }
                        item {
                            SectionTitle("干预处方编排")
                            InterventionPrescriptionPanel(
                                planType = interventionPlanType,
                                durationInput = interventionDurationInput,
                                frequencyInput = interventionFrequencyInput,
                                riskLevel = interventionRiskLevel,
                                prescriptionText = interventionPrescriptionText,
                                onPlanTypeChange = { interventionPlanType = it },
                                onDurationChange = { interventionDurationInput = it },
                                onFrequencyChange = { interventionFrequencyInput = it },
                                onGenerate = {
                                    val duration = interventionDurationInput.toIntOrNull()
                                    if (duration == null || duration <= 0) {
                                        interventionPrescriptionText = "请输入有效的处方周期"
                                    } else {
                                        val intensity = when (interventionRiskLevel) {
                                            "高风险" -> "高强度管理"
                                            "中风险" -> "中强度管理"
                                            else -> "基础管理"
                                        }
                                        interventionPrescriptionText =
                                            "类型：$interventionPlanType；周期：${duration}天；频次：$interventionFrequencyInput；强度：$intensity。执行项：饮食、运动、睡眠、情绪四维联动。"
                                    }
                                }
                            )
                        }
                        item {
                            SectionTitle("随访闭环")
                            InterventionFollowUpPanel(
                                dayInput = interventionFollowDayInput,
                                adherenceInput = interventionAdherenceInput,
                                symptomInput = interventionSymptomInput,
                                status = interventionFollowStatus,
                                records = interventionFollowRecords,
                                onDayChange = { interventionFollowDayInput = it },
                                onAdherenceChange = { interventionAdherenceInput = it },
                                onSymptomChange = { interventionSymptomInput = it },
                                onAdd = {
                                    val adherence = interventionAdherenceInput.toIntOrNull()
                                    if (interventionFollowDayInput.isBlank() || adherence == null || interventionSymptomInput.isBlank()) {
                                        interventionFollowStatus = "请完整填写随访信息"
                                    } else {
                                        interventionFollowRecords.add(
                                            InterventionFollowUpRecord(
                                                day = interventionFollowDayInput,
                                                adherence = adherence,
                                                symptom = interventionSymptomInput
                                            )
                                        )
                                        val avgAdherence = interventionFollowRecords.map { it.adherence }.average().toInt()
                                        interventionFollowStatus = "已记录随访，当前平均依从性${avgAdherence}%"
                                    }
                                }
                            )
                        }
                        item {
                            SectionTitle("数据与安全闭环")
                            DataSecurityClosurePanel(
                                actionInput = securityActionInput,
                                status = securityStatus,
                                integrity = securityIntegrity,
                                logs = securityLogs,
                                onActionChange = { securityActionInput = it },
                                onRecord = {
                                    if (securityActionInput.isBlank()) {
                                        securityStatus = "请输入操作内容"
                                    } else {
                                        val event =
                                            "${System.currentTimeMillis()}|模块:${module.title}|风险:${interventionRiskLevel}|操作:${securityActionInput}"
                                        when (val result = secureStorage.appendAuditEvent(event)) {
                                            is OperationResult.Success -> {
                                                securityStatus = "已写入安全日志"
                                                when (val logsResult = secureStorage.readAuditEvents()) {
                                                    is OperationResult.Success -> {
                                                        securityLogs.clear()
                                                        securityLogs.addAll(logsResult.data.take(8))
                                                    }
                                                    is OperationResult.Failure -> securityStatus = logsResult.message
                                                }
                                            }
                                            is OperationResult.Failure -> securityStatus = result.message
                                        }
                                    }
                                },
                                onLoad = {
                                    when (val logsResult = secureStorage.readAuditEvents()) {
                                        is OperationResult.Success -> {
                                            securityLogs.clear()
                                            securityLogs.addAll(logsResult.data.take(8))
                                            securityStatus = "已读取${logsResult.data.size}条安全日志"
                                        }
                                        is OperationResult.Failure -> securityStatus = logsResult.message
                                    }
                                },
                                onVerify = {
                                    when (val verifyResult = secureStorage.verifyAuditEventsIntegrity()) {
                                        is OperationResult.Success -> {
                                            securityIntegrity = if (verifyResult.data) "完整性校验通过" else "完整性校验失败"
                                        }
                                        is OperationResult.Failure -> securityIntegrity = verifyResult.message
                                    }
                                }
                            )
                        }
                        item {
                            SectionTitle("干预方案")
                            PlanPanel(navState.planResult)
                        }
                        item {
                            SectionTitle("本地隐私存储")
                            SecureStoragePanel()
                        }
                        item {
                            SectionTitle("干预数据同步")
                            CloudSyncPanel(
                                baseUrl = baseUrl,
                                username = cloudUsername,
                                password = cloudPassword,
                                token = cloudToken,
                                status = cloudStatus,
                                backupStatus = backupStatus,
                                kgKeyword = kgKeyword,
                                kgStatus = kgStatus,
                                visionImageUrl = visionImageUrl,
                                visionQuestion = visionQuestion,
                                visionStatus = visionStatus,
                                healthStatus = cloudHealthStatus,
                                requestLogs = cloudRequestLogs,
                                avgLatencyMs = cloudAvgLatencyMs,
                                successRate = CloudApiClient.calculateSuccessRate(cloudSuccessCount, cloudFailureCount),
                                onBaseUrlChange = { baseUrl = it },
                                onUsernameChange = { cloudUsername = it },
                                onPasswordChange = { cloudPassword = it },
                                onKgKeywordChange = { kgKeyword = it },
                                onVisionImageUrlChange = { visionImageUrl = it },
                                onVisionQuestionChange = { visionQuestion = it },
                                onHealthCheck = {
                                    if (!CloudApiClient.isLikelyValidBaseUrl(baseUrl)) {
                                        cloudHealthStatus = "云端地址无效"
                                        appendCloudLog("健康检查阻断-地址无效")
                                    } else {
                                        coroutineScope.launch {
                                            val startAt = System.currentTimeMillis()
                                            when (val result = cloudClient.checkHealth()) {
                                                is OperationResult.Success -> {
                                                    cloudHealthStatus = "连通正常 HTTP ${result.data.statusCode}"
                                                    appendCloudLog("健康检查成功")
                                                    updateCloudMetric(System.currentTimeMillis() - startAt, true)
                                                }
                                                is OperationResult.Failure -> {
                                                    cloudHealthStatus = result.message
                                                    appendCloudLog("健康检查失败")
                                                    updateCloudMetric(System.currentTimeMillis() - startAt, false)
                                                }
                                            }
                                        }
                                    }
                                },
                                onRegister = {
                                    coroutineScope.launch {
                                        val startAt = System.currentTimeMillis()
                                        when (val result = cloudClient.register(cloudUsername, cloudPassword)) {
                                            is OperationResult.Success -> {
                                                cloudToken = result.data.token
                                                cloudStatus = "注册成功"
                                                appendCloudLog("注册成功")
                                                updateCloudMetric(System.currentTimeMillis() - startAt, true)
                                            }
                                            is OperationResult.Failure -> {
                                                cloudStatus = result.message
                                                appendCloudLog("注册失败")
                                                updateCloudMetric(System.currentTimeMillis() - startAt, false)
                                            }
                                        }
                                    }
                                },
                                onLogin = {
                                    coroutineScope.launch {
                                        val startAt = System.currentTimeMillis()
                                        when (val result = cloudClient.login(cloudUsername, cloudPassword)) {
                                            is OperationResult.Success -> {
                                                cloudToken = result.data.token
                                                cloudStatus = "登录成功"
                                                appendCloudLog("登录成功")
                                                updateCloudMetric(System.currentTimeMillis() - startAt, true)
                                            }
                                            is OperationResult.Failure -> {
                                                cloudStatus = result.message
                                                appendCloudLog("登录失败")
                                                updateCloudMetric(System.currentTimeMillis() - startAt, false)
                                            }
                                        }
                                    }
                                },
                                onSync = {
                                    if (cloudToken.isBlank()) {
                                        cloudStatus = "请先完成登录"
                                        appendCloudLog("同步阻断-未登录")
                                    } else {
                                        coroutineScope.launch {
                                            val startAt = System.currentTimeMillis()
                                            val payload = mapOf(
                                                "summary" to "${module.title}同步记录",
                                                    "score" to navState.inferenceResult,
                                                "phone" to "13800000000",
                                                "timestamp" to System.currentTimeMillis()
                                            )
                                            when (val result = cloudClient.syncData(
                                                token = cloudToken,
                                                module = module.type.name,
                                                payload = payload
                                            )) {
                                                is OperationResult.Success -> {
                                                    cloudStatus = "同步成功，记录ID:${result.data.recordId}"
                                                    appendCloudLog("同步成功")
                                                    updateCloudMetric(System.currentTimeMillis() - startAt, true)
                                                }
                                                is OperationResult.Failure -> {
                                                    cloudStatus = result.message
                                                    appendCloudLog("同步失败")
                                                    updateCloudMetric(System.currentTimeMillis() - startAt, false)
                                                }
                                            }
                                        }
                                    }
                                },
                                onBackup = {
                                    if (cloudToken.isBlank()) {
                                        cloudStatus = "请先完成登录"
                                        appendCloudLog("备份阻断-未登录")
                                    } else {
                                        coroutineScope.launch {
                                            val startAt = System.currentTimeMillis()
                                            when (val result = cloudClient.backupData(cloudToken)) {
                                                is OperationResult.Success -> {
                                                    backupStatus = "备份记录数:${result.data.count}"
                                                    appendCloudLog("备份成功")
                                                    updateCloudMetric(System.currentTimeMillis() - startAt, true)
                                                }
                                                is OperationResult.Failure -> {
                                                    backupStatus = result.message
                                                    appendCloudLog("备份失败")
                                                    updateCloudMetric(System.currentTimeMillis() - startAt, false)
                                                }
                                            }
                                        }
                                    }
                                },
                                onQueryKg = {
                                    if (cloudToken.isBlank()) {
                                        cloudStatus = "请先完成登录"
                                        appendCloudLog("知识图谱查询阻断-未登录")
                                    } else {
                                        coroutineScope.launch {
                                            val startAt = System.currentTimeMillis()
                                            when (val result = cloudClient.queryKg(cloudToken, kgKeyword)) {
                                                is OperationResult.Success -> {
                                                    kgStatus = "命中结果数:${result.data.count}"
                                                    appendCloudLog("知识图谱查询成功")
                                                    updateCloudMetric(System.currentTimeMillis() - startAt, true)
                                                }
                                                is OperationResult.Failure -> {
                                                    kgStatus = result.message
                                                    appendCloudLog("知识图谱查询失败")
                                                    updateCloudMetric(System.currentTimeMillis() - startAt, false)
                                                }
                                            }
                                        }
                                    }
                                },
                                onAnalyzeVision = {
                                    if (cloudToken.isBlank()) {
                                        cloudStatus = "请先完成登录"
                                        appendCloudLog("多模态识别阻断-未登录")
                                    } else if (visionImageUrl.isBlank()) {
                                        visionStatus = "请填写图片地址"
                                        appendCloudLog("多模态识别阻断-缺少图片")
                                    } else {
                                        coroutineScope.launch {
                                            val startAt = System.currentTimeMillis()
                                            when (val result = cloudClient.analyzeVision(
                                                token = cloudToken,
                                                module = module.type.name,
                                                imageUrl = visionImageUrl,
                                                question = visionQuestion
                                            )) {
                                                is OperationResult.Success -> {
                                                    visionStatus =
                                                        "来源:${result.data.provider} 置信度:${result.data.confidence}% ${result.data.summary}"
                                                    appendCloudLog("多模态识别成功")
                                                    updateCloudMetric(System.currentTimeMillis() - startAt, true)
                                                }
                                                is OperationResult.Failure -> {
                                                    visionStatus = result.message
                                                    appendCloudLog("多模态识别失败")
                                                    updateCloudMetric(System.currentTimeMillis() - startAt, false)
                                                }
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CloudSyncPanel(
    baseUrl: String,
    username: String,
    password: String,
    token: String,
    status: String,
    backupStatus: String,
    kgKeyword: String,
    kgStatus: String,
    visionImageUrl: String,
    visionQuestion: String,
    visionStatus: String,
    healthStatus: String,
    requestLogs: List<String>,
    avgLatencyMs: Long,
    successRate: Int,
    onBaseUrlChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onKgKeywordChange: (String) -> Unit,
    onVisionImageUrlChange: (String) -> Unit,
    onVisionQuestionChange: (String) -> Unit,
    onHealthCheck: () -> Unit,
    onRegister: () -> Unit,
    onLogin: () -> Unit,
    onSync: () -> Unit,
    onBackup: () -> Unit,
    onQueryKg: () -> Unit,
    onAnalyzeVision: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            OutlinedTextField(
                value = baseUrl,
                onValueChange = onBaseUrlChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("云端地址") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = username,
                onValueChange = onUsernameChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("账号") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = password,
                onValueChange = onPasswordChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("密码") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onHealthCheck) {
                    Text(text = "健康检查")
                }
                Button(onClick = onRegister) {
                    Text(text = "注册")
                }
                Button(onClick = onLogin) {
                    Text(text = "登录")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onSync) {
                Text(text = "同步数据")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onBackup) {
                Text(text = "拉取备份")
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = kgKeyword,
                onValueChange = onKgKeywordChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("知识图谱关键词") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onQueryKg) {
                Text(text = "查询知识图谱")
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = visionImageUrl,
                onValueChange = onVisionImageUrlChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("多模态图片URL") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = visionQuestion,
                onValueChange = onVisionQuestionChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("多模态问题") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onAnalyzeVision) {
                Text(text = "调用多模态识别")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "状态：$status", style = MaterialTheme.typography.bodySmall)
            Text(text = "连通性：$healthStatus", style = MaterialTheme.typography.bodySmall)
            Text(text = "平均耗时：${avgLatencyMs}ms", style = MaterialTheme.typography.bodySmall)
            Text(text = "成功率：${successRate}%", style = MaterialTheme.typography.bodySmall)
            if (token.isNotBlank()) {
                Text(text = "令牌：${token.take(16)}...", style = MaterialTheme.typography.bodySmall)
            }
            if (backupStatus.isNotBlank()) {
                Text(text = "备份：$backupStatus", style = MaterialTheme.typography.bodySmall)
            }
            if (kgStatus.isNotBlank()) {
                Text(text = "知识图谱：$kgStatus", style = MaterialTheme.typography.bodySmall)
            }
            if (visionStatus.isNotBlank()) {
                Text(text = "多模态：$visionStatus", style = MaterialTheme.typography.bodySmall)
            }
            if (requestLogs.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "最近请求", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                requestLogs.take(5).forEach { log ->
                    Text(text = "• $log", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun HomeHeroBanner(selectedTitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.secondaryContainer,
                            MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "健康飞行舱",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "AI 驱动的饮食、运动、睡眠、干预协同管理",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "当前已选：$selectedTitle",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ModuleWorkflowPanel(
    workflow: ModuleWorkflow,
    progress: ModuleWorkflowProgress
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = "目标：${workflow.goal}", style = MaterialTheme.typography.bodySmall)
            Text(text = "输入：${workflow.input}", style = MaterialTheme.typography.bodySmall)
            Text(text = "分析：${workflow.analyze}", style = MaterialTheme.typography.bodySmall)
            Text(text = "执行：${workflow.action}", style = MaterialTheme.typography.bodySmall)
            Text(text = "记录：${workflow.record}", style = MaterialTheme.typography.bodySmall)
            Text(text = "复盘：${workflow.review}", style = MaterialTheme.typography.bodySmall)
            Text(
                text = "闭环完成度：${progress.completionPercent}%",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            LinearProgressIndicator(
                progress = { progress.completionPercent / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(12.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Text(text = "完成标准", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            workflow.doneCriteria.forEachIndexed { index, criteria ->
                val reached = progress.criteriaCompletion.getOrElse(index) { false }
                val marker = if (reached) "✓" else "○"
                Text(text = "$marker $criteria", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun ModuleCard(
    module: HealthModule,
    isSelected: Boolean,
    onEnter: (HealthModule) -> Unit
) {
    val background = if (isSelected) {
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    } else {
        CardDefaults.cardColors()
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEnter(module) },
        colors = background,
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 6.dp else 2.dp),
        border = if (isSelected) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
        } else {
            null
        }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = module.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = module.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                module.actions.take(3).forEach { action ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = action,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { onEnter(module) },
                enabled = !isSelected
            ) {
                Text(text = if (isSelected) "已选中" else "进入模块")
            }
        }
    }
}

@Composable
private fun InferencePanel(
    selectedModule: HealthModule,
    inferenceResult: String,
    onRun: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "当前模块：${selectedModule.title}",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onRun) {
                Text(text = "运行本地推理")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "推理结果：$inferenceResult", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun PlanPanel(planResult: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = planResult, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

data class DietMealRecord(
    val mealType: String,
    val foodName: String,
    val calories: Int,
    val protein: Int,
    val carb: Int,
    val fat: Int
)

@Composable
private fun DietCapturePanel(
    imageUrl: String,
    question: String,
    result: String,
    capturedPhoto: Bitmap?,
    onImageUrlChange: (String) -> Unit,
    onQuestionChange: (String) -> Unit,
    onTakePhoto: () -> Unit,
    onAnalyze: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Button(onClick = onTakePhoto) {
                Text(text = "打开相机拍照")
            }
            if (capturedPhoto != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Image(
                    bitmap = capturedPhoto.asImageBitmap(),
                    contentDescription = "拍照预览",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = imageUrl,
                onValueChange = onImageUrlChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("图片地址") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = question,
                onValueChange = onQuestionChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("识别问题") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onAnalyze) {
                Text(text = "识别当前食物")
            }
            if (result.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = result, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun DietMealEntryPanel(
    mealType: String,
    foodName: String,
    caloriesInput: String,
    proteinInput: String,
    carbInput: String,
    fatInput: String,
    status: String,
    onMealTypeChange: (String) -> Unit,
    onFoodNameChange: (String) -> Unit,
    onCaloriesChange: (String) -> Unit,
    onProteinChange: (String) -> Unit,
    onCarbChange: (String) -> Unit,
    onFatChange: (String) -> Unit,
    onAdd: () -> Unit
) {
    val mealTypes = listOf("早餐", "午餐", "晚餐", "加餐")
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "餐次", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                mealTypes.forEach { item ->
                    Button(
                        onClick = { onMealTypeChange(item) },
                        enabled = item != mealType
                    ) {
                        Text(text = if (item == mealType) "已选$item" else item)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = foodName,
                onValueChange = onFoodNameChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("食物名称") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = caloriesInput,
                onValueChange = onCaloriesChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("热量(kcal)") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = proteinInput,
                onValueChange = onProteinChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("蛋白质(g)") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = carbInput,
                onValueChange = onCarbChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("碳水(g)") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = fatInput,
                onValueChange = onFatChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("脂肪(g)") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onAdd) {
                Text(text = "记录到今日饮食")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = status, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun DietNutritionStatsPanel(records: List<DietMealRecord>) {
    val calorieTarget = 1800
    val proteinTarget = 90
    val carbTarget = 230
    val fatTarget = 60
    val totalCalories = records.sumOf { it.calories }
    val totalProtein = records.sumOf { it.protein }
    val totalCarb = records.sumOf { it.carb }
    val totalFat = records.sumOf { it.fat }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = "今日总热量：$totalCalories / $calorieTarget kcal", style = MaterialTheme.typography.bodyMedium)
            Text(text = "蛋白质：$totalProtein / $proteinTarget g", style = MaterialTheme.typography.bodySmall)
            Text(text = "碳水：$totalCarb / $carbTarget g", style = MaterialTheme.typography.bodySmall)
            Text(text = "脂肪：$totalFat / $fatTarget g", style = MaterialTheme.typography.bodySmall)
            if (records.isEmpty()) {
                Text(text = "暂无饮食记录", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun DietDailyClosurePanel(records: List<DietMealRecord>) {
    val mealCount = records.size
    val totalCalories = records.sumOf { it.calories }
    val reachedMealGoal = mealCount >= 3
    val reachedCalorieRange = totalCalories in 1300..2200
    val completedSteps = listOf(reachedMealGoal, reachedCalorieRange).count { it }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = "识别：${if (records.isNotEmpty()) "已完成" else "未完成"}", style = MaterialTheme.typography.bodySmall)
            Text(text = "记录：${if (reachedMealGoal) "已完成(≥3餐)" else "未完成"}", style = MaterialTheme.typography.bodySmall)
            Text(text = "复盘：${if (reachedCalorieRange) "热量在合理区间" else "建议调整热量结构"}", style = MaterialTheme.typography.bodySmall)
            Text(text = "闭环完成度：${completedSteps * 50}%", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            if (records.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "今日记录", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                records.takeLast(5).forEach {
                    Text(
                        text = "• ${it.mealType} ${it.foodName} ${it.calories}kcal / P${it.protein} C${it.carb} F${it.fat}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

data class ExerciseDayRecord(
    val day: String,
    val minutes: Int,
    val goalType: String
)

@Composable
private fun ExerciseTrainingPlanPanel(
    goalType: String,
    minutesInput: String,
    daysInput: String,
    planText: String,
    onGoalTypeChange: (String) -> Unit,
    onMinutesChange: (String) -> Unit,
    onDaysChange: (String) -> Unit,
    onGenerate: () -> Unit
) {
    val goalOptions = listOf("减脂", "增肌", "体能提升")
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "训练目标", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                goalOptions.forEach { option ->
                    Button(
                        onClick = { onGoalTypeChange(option) },
                        enabled = option != goalType
                    ) {
                        Text(text = if (option == goalType) "已选$option" else option)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = minutesInput,
                onValueChange = onMinutesChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("单次训练时长(分钟)") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = daysInput,
                onValueChange = onDaysChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("每周训练天数") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onGenerate) {
                Text(text = "生成训练计划")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = planText, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ExerciseActionFeedbackPanel(
    actionName: String,
    accuracyInput: String,
    stabilityInput: String,
    breathInput: String,
    feedbackText: String,
    onActionNameChange: (String) -> Unit,
    onAccuracyChange: (String) -> Unit,
    onStabilityChange: (String) -> Unit,
    onBreathChange: (String) -> Unit,
    onEvaluate: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            OutlinedTextField(
                value = actionName,
                onValueChange = onActionNameChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("动作名称") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = accuracyInput,
                onValueChange = onAccuracyChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("动作准确度(0-100)") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = stabilityInput,
                onValueChange = onStabilityChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("动作稳定性(0-100)") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = breathInput,
                onValueChange = onBreathChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("呼吸节律(0-100)") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onEvaluate) {
                Text(text = "生成动作反馈")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = feedbackText, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ExerciseWeeklyProgressPanel(
    records: List<ExerciseDayRecord>,
    status: String,
    onCompleteToday: () -> Unit
) {
    val totalMinutes = records.sumOf { it.minutes }
    val goalTypes = records.map { it.goalType }.distinct().joinToString(separator = "、")
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(onClick = onCompleteToday) {
                Text(text = "完成今日训练")
            }
            Text(text = status, style = MaterialTheme.typography.bodySmall)
            Text(text = "本周训练次数：${records.size}", style = MaterialTheme.typography.bodySmall)
            Text(text = "本周训练总时长：${totalMinutes}分钟", style = MaterialTheme.typography.bodySmall)
            Text(
                text = if (goalTypes.isBlank()) "当前目标：未设置" else "本周目标类型：$goalTypes",
                style = MaterialTheme.typography.bodySmall
            )
            if (records.isNotEmpty()) {
                Text(text = "最近训练", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                records.takeLast(5).forEach { record ->
                    Text(
                        text = "• ${record.day} ${record.goalType} ${record.minutes}分钟",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

data class SleepLogRecord(
    val date: String,
    val durationHours: Double,
    val quality: Int,
    val wakeCount: Int
)

@Composable
private fun SleepLogPanel(
    dateInput: String,
    hoursInput: String,
    qualityInput: String,
    wakeCountInput: String,
    status: String,
    onDateChange: (String) -> Unit,
    onHoursChange: (String) -> Unit,
    onQualityChange: (String) -> Unit,
    onWakeCountChange: (String) -> Unit,
    onAddLog: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = dateInput,
                onValueChange = onDateChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("日期(YYYY-MM-DD)") }
            )
            OutlinedTextField(
                value = hoursInput,
                onValueChange = onHoursChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("睡眠时长(小时)") }
            )
            OutlinedTextField(
                value = qualityInput,
                onValueChange = onQualityChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("主观睡眠质量(0-100)") }
            )
            OutlinedTextField(
                value = wakeCountInput,
                onValueChange = onWakeCountChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("夜间醒来次数") }
            )
            Button(onClick = onAddLog) {
                Text(text = "保存睡眠日志")
            }
            Text(text = status, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SleepEveningAssessmentPanel(
    stressInput: String,
    screenMinutesInput: String,
    lateCoffeeInput: String,
    result: String,
    onStressChange: (String) -> Unit,
    onScreenMinutesChange: (String) -> Unit,
    onLateCoffeeChange: (String) -> Unit,
    onEvaluate: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = stressInput,
                onValueChange = onStressChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("当前压力值(0-100)") }
            )
            OutlinedTextField(
                value = screenMinutesInput,
                onValueChange = onScreenMinutesChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("睡前屏幕时长(分钟)") }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onLateCoffeeChange("否") },
                    enabled = lateCoffeeInput != "否"
                ) {
                    Text(text = if (lateCoffeeInput == "否") "已选 无咖啡因" else "无咖啡因")
                }
                Button(
                    onClick = { onLateCoffeeChange("是") },
                    enabled = lateCoffeeInput != "是"
                ) {
                    Text(text = if (lateCoffeeInput == "是") "已选 有咖啡因" else "有咖啡因")
                }
            }
            Button(onClick = onEvaluate) {
                Text(text = "生成晚间评估")
            }
            Text(text = result, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SleepTrendPanel(records: List<SleepLogRecord>) {
    val averageHours = if (records.isNotEmpty()) records.map { it.durationHours }.average() else 0.0
    val averageQuality = if (records.isNotEmpty()) records.map { it.quality }.average() else 0.0
    val averageWake = if (records.isNotEmpty()) records.map { it.wakeCount }.average() else 0.0
    val trendMessage = when {
        records.size < 3 -> "记录不足，建议连续记录3天以上"
        averageHours < 6.5 -> "睡眠时长偏低，建议提前入睡"
        averageQuality < 70 -> "睡眠质量偏低，建议优化睡前流程"
        averageWake > 2 -> "夜醒偏多，建议减少晚间刺激因素"
        else -> "趋势稳定，继续保持当前睡眠习惯"
    }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = "日志数量：${records.size}", style = MaterialTheme.typography.bodySmall)
            Text(text = "平均时长：${"%.1f".format(averageHours)}小时", style = MaterialTheme.typography.bodySmall)
            Text(text = "平均质量：${averageQuality.toInt()}分", style = MaterialTheme.typography.bodySmall)
            Text(text = "平均夜醒：${"%.1f".format(averageWake)}次", style = MaterialTheme.typography.bodySmall)
            Text(text = "趋势结论：$trendMessage", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            if (records.isNotEmpty()) {
                Text(text = "最近日志", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                records.takeLast(5).forEach { record ->
                    Text(
                        text = "• ${record.date} ${record.durationHours}h 质量${record.quality} 夜醒${record.wakeCount}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

data class InterventionFollowUpRecord(
    val day: String,
    val adherence: Int,
    val symptom: String
)

@Composable
private fun InterventionRiskStratificationPanel(
    sbpInput: String,
    dbpInput: String,
    glucoseInput: String,
    bmiInput: String,
    moodInput: String,
    riskLevel: String,
    summary: String,
    onSbpChange: (String) -> Unit,
    onDbpChange: (String) -> Unit,
    onGlucoseChange: (String) -> Unit,
    onBmiChange: (String) -> Unit,
    onMoodChange: (String) -> Unit,
    onEvaluate: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = sbpInput,
                onValueChange = onSbpChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("收缩压(mmHg)") }
            )
            OutlinedTextField(
                value = dbpInput,
                onValueChange = onDbpChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("舒张压(mmHg)") }
            )
            OutlinedTextField(
                value = glucoseInput,
                onValueChange = onGlucoseChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("空腹血糖(mmol/L)") }
            )
            OutlinedTextField(
                value = bmiInput,
                onValueChange = onBmiChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("BMI") }
            )
            OutlinedTextField(
                value = moodInput,
                onValueChange = onMoodChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("情绪评分(0-100)") }
            )
            Button(onClick = onEvaluate) {
                Text(text = "计算风险等级")
            }
            Text(text = "风险等级：$riskLevel", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(text = summary, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun InterventionPrescriptionPanel(
    planType: String,
    durationInput: String,
    frequencyInput: String,
    riskLevel: String,
    prescriptionText: String,
    onPlanTypeChange: (String) -> Unit,
    onDurationChange: (String) -> Unit,
    onFrequencyChange: (String) -> Unit,
    onGenerate: () -> Unit
) {
    val planTypes = listOf("生活方式", "药物协同", "心理支持")
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "处方类型", style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                planTypes.forEach { type ->
                    Button(onClick = { onPlanTypeChange(type) }, enabled = type != planType) {
                        Text(text = if (type == planType) "已选$type" else type)
                    }
                }
            }
            OutlinedTextField(
                value = durationInput,
                onValueChange = onDurationChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("处方周期(天)") }
            )
            OutlinedTextField(
                value = frequencyInput,
                onValueChange = onFrequencyChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("执行频次") }
            )
            Text(text = "当前风险：$riskLevel", style = MaterialTheme.typography.bodySmall)
            Button(onClick = onGenerate) {
                Text(text = "编排干预处方")
            }
            Text(text = prescriptionText, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun InterventionFollowUpPanel(
    dayInput: String,
    adherenceInput: String,
    symptomInput: String,
    status: String,
    records: List<InterventionFollowUpRecord>,
    onDayChange: (String) -> Unit,
    onAdherenceChange: (String) -> Unit,
    onSymptomChange: (String) -> Unit,
    onAdd: () -> Unit
) {
    val avgAdherence = if (records.isNotEmpty()) records.map { it.adherence }.average().toInt() else 0
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = dayInput,
                onValueChange = onDayChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("随访时间点") }
            )
            OutlinedTextField(
                value = adherenceInput,
                onValueChange = onAdherenceChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("依从性(0-100)") }
            )
            OutlinedTextField(
                value = symptomInput,
                onValueChange = onSymptomChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("症状变化") }
            )
            Button(onClick = onAdd) {
                Text(text = "记录随访")
            }
            Text(text = status, style = MaterialTheme.typography.bodySmall)
            Text(text = "累计随访：${records.size}次，平均依从性：${avgAdherence}%", style = MaterialTheme.typography.bodySmall)
            if (records.isNotEmpty()) {
                records.takeLast(5).forEach { record ->
                    Text(
                        text = "• ${record.day} 依从${record.adherence}% 症状:${record.symptom}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
private fun DataSecurityClosurePanel(
    actionInput: String,
    status: String,
    integrity: String,
    logs: List<String>,
    onActionChange: (String) -> Unit,
    onRecord: () -> Unit,
    onLoad: () -> Unit,
    onVerify: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = actionInput,
                onValueChange = onActionChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("安全操作内容") }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onRecord) {
                    Text(text = "记录日志")
                }
                Button(onClick = onLoad) {
                    Text(text = "读取日志")
                }
                Button(onClick = onVerify) {
                    Text(text = "完整性校验")
                }
            }
            Text(text = "状态：$status", style = MaterialTheme.typography.bodySmall)
            Text(text = "校验：$integrity", style = MaterialTheme.typography.bodySmall)
            if (logs.isNotEmpty()) {
                Text(text = "最近日志", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                logs.take(5).forEach { item ->
                    Text(text = "• $item", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun HardwareTestPanel(
    hardwareStatus: String,
    hardwareDetails: HardwareTestResult?,
    onRequestPermission: () -> Unit,
    onRunTest: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onRequestPermission) {
                    Text(text = "请求权限")
                }
                Button(onClick = onRunTest) {
                    Text(text = "运行测试")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "状态：$hardwareStatus", style = MaterialTheme.typography.bodySmall)
            hardwareDetails?.let { details ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "摄像头数量：${details.cameraCount}，权限：${permissionLabel(details.cameraPermission)}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "加速度传感器：${supportLabel(details.hasAccelerometer)}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "陀螺仪：${supportLabel(details.hasGyroscope)}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "麦克风：${supportLabel(details.hasMicrophone)}，权限：${permissionLabel(details.micPermission)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun SecureStoragePanel() {
    val context = LocalContext.current
    val storage = remember(context) { EncryptedPrefsStorage(context) }
    var inputText by remember { mutableStateOf("") }
    var decryptedText by remember { mutableStateOf("") }
    var statusText by remember { mutableStateOf("未存储") }
    var cipherLength by remember { mutableStateOf(storage.readCipherTextLength("payload")) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("输入需要加密的内容") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    // 本地加密保存，同时处理异常提示
                    when (val result = storage.savePlainText("payload", inputText)) {
                        is OperationResult.Success -> {
                            statusText = "已本地加密保存"
                            cipherLength = storage.readCipherTextLength("payload")
                        }
                        is OperationResult.Failure -> {
                            statusText = result.message
                        }
                    }
                }) {
                    Text(text = "加密保存")
                }
                Button(onClick = {
                    // 本地解密读取，同时处理异常提示
                    when (val result = storage.readPlainText("payload")) {
                        is OperationResult.Success -> {
                            decryptedText = result.data
                            statusText = "已解密读取"
                        }
                        is OperationResult.Failure -> {
                            decryptedText = ""
                            statusText = result.message
                        }
                    }
                }) {
                    Text(text = "解密读取")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "状态：$statusText", style = MaterialTheme.typography.bodySmall)
            if (cipherLength > 0) {
                Text(text = "密文长度：$cipherLength", style = MaterialTheme.typography.bodySmall)
            }
            if (decryptedText.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "解密内容：$decryptedText", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun RoomStoragePanel(
    roomStatus: String,
    latestRecord: String,
    onSave: () -> Unit,
    onRead: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onSave) {
                    Text(text = "写入记录")
                }
                Button(onClick = onRead) {
                    Text(text = "读取记录")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "状态：$roomStatus", style = MaterialTheme.typography.bodySmall)
            if (latestRecord.isNotBlank()) {
                Text(text = "最新记录：$latestRecord", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

private fun resolvePlanResult(module: HealthModule): String {
    return when (val plan = HealthPlanRepository.generatePlan(module)) {
        is OperationResult.Success -> plan.data
        is OperationResult.Failure -> plan.message
    }
}

private fun resolveInferenceResult(
    context: android.content.Context,
    module: HealthModule
): String {
    // 先做硬件能力校验，避免因硬件不可用导致推理失败
    when (val hardware = HardwareCapabilityChecker.checkForModule(context, module)) {
        is OperationResult.Failure -> return hardware.message
        is OperationResult.Success -> Unit
    }

    return when (val inference = LocalInferenceEngine.runForModule(module)) {
        is OperationResult.Success -> "${inference.data.summary}（置信度${inference.data.confidence}%）"
        is OperationResult.Failure -> inference.message
    }
}

private fun supportLabel(supported: Boolean): String {
    return if (supported) "支持" else "不支持"
}

private fun permissionLabel(granted: Boolean): String {
    return if (granted) "已授权" else "未授权"
}
