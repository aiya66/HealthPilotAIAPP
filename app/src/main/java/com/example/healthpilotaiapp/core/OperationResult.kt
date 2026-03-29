package com.example.healthpilotaiapp.core

// 统一结果封装，便于在各层进行成功/失败的显式处理
sealed class OperationResult<out T> {
    data class Success<T>(val data: T) : OperationResult<T>()
    data class Failure(val message: String, val cause: Throwable? = null) : OperationResult<Nothing>()
}
