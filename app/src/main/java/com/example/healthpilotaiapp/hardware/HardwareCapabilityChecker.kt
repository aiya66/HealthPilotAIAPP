package com.example.healthpilotaiapp.hardware

import android.content.Context
import android.content.pm.PackageManager
import com.example.healthpilotaiapp.core.OperationResult
import com.example.healthpilotaiapp.model.HealthModule
import com.example.healthpilotaiapp.model.ModuleType

// 硬件能力检测，适配 OPPO 等机型时优先检查硬件是否可用
object HardwareCapabilityChecker {
    fun checkForModule(context: Context, module: HealthModule): OperationResult<Unit> {
        val packageManager = context.packageManager
        val missing = mutableListOf<String>()

        when (module.type) {
            ModuleType.DIET -> {
                if (!packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)) {
                    missing.add("摄像头")
                }
            }
            ModuleType.EXERCISE -> {
                if (!packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)) {
                    missing.add("摄像头")
                }
            }
            ModuleType.SLEEP -> {
                if (!packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)) {
                    missing.add("摄像头")
                }
                if (!packageManager.hasSystemFeature(PackageManager.FEATURE_MICROPHONE)) {
                    missing.add("麦克风")
                }
            }
            ModuleType.INTERVENTION -> Unit
        }

        return if (missing.isEmpty()) {
            OperationResult.Success(Unit)
        } else {
            OperationResult.Failure("硬件不可用：${missing.joinToString("、")}")
        }
    }
}
