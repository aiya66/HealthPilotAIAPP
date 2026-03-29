package com.example.healthpilotaiapp.hardware

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.hardware.camera2.CameraManager
import androidx.core.content.ContextCompat
import com.example.healthpilotaiapp.core.OperationResult

// 硬件调用测试结果模型
data class HardwareTestResult(
    val cameraCount: Int,
    val hasAccelerometer: Boolean,
    val hasGyroscope: Boolean,
    val hasMicrophone: Boolean,
    val cameraPermission: Boolean,
    val micPermission: Boolean
)

// 硬件测试入口，适配 OPPO 等机型的基础检查
object HardwareTestRunner {
    fun run(context: Context): OperationResult<HardwareTestResult> {
        return try {
            val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
            val packageManager = context.packageManager

            val cameraCount = cameraManager.cameraIdList.size
            val hasAccelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null
            val hasGyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE) != null
            val hasMicrophone = packageManager.hasSystemFeature(PackageManager.FEATURE_MICROPHONE)
            val cameraPermission = ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
            val micPermission = ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED

            OperationResult.Success(
                HardwareTestResult(
                    cameraCount = cameraCount,
                    hasAccelerometer = hasAccelerometer,
                    hasGyroscope = hasGyroscope,
                    hasMicrophone = hasMicrophone,
                    cameraPermission = cameraPermission,
                    micPermission = micPermission
                )
            )
        } catch (exception: Exception) {
            // 硬件服务不可用或调用异常时返回错误信息
            OperationResult.Failure("硬件服务调用失败", exception)
        }
    }
}
