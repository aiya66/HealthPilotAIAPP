package com.example.healthpilotaiapp.data

import com.example.healthpilotaiapp.core.OperationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit

data class TokenResult(
    val token: String,
    val expiresAt: Long
)

data class SyncResult(
    val recordId: Long,
    val createdAt: Long
)

data class BackupResult(
    val count: Int
)

data class KgResult(
    val count: Int
)

data class VisionResult(
    val summary: String,
    val confidence: Int,
    val provider: String
)

data class CloudHealthResult(
    val reachable: Boolean,
    val statusCode: Int,
    val message: String
)

class CloudApiClient(private val baseUrl: String) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .build()

    suspend fun register(username: String, password: String): OperationResult<TokenResult> {
        if (username.isBlank() || password.isBlank()) {
            return OperationResult.Failure("账号或密码不能为空")
        }
        val body = JSONObject()
            .put("username", username)
            .put("password", password)
            .toString()
            .toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url(url("/auth/register"))
            .post(body)
            .build()
        return executeToken(request)
    }

    suspend fun login(username: String, password: String): OperationResult<TokenResult> {
        if (username.isBlank() || password.isBlank()) {
            return OperationResult.Failure("账号或密码不能为空")
        }
        val body = JSONObject()
            .put("username", username)
            .put("password", password)
            .toString()
            .toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url(url("/auth/login"))
            .post(body)
            .build()
        return executeToken(request)
    }

    suspend fun syncData(
        token: String,
        module: String,
        payload: Map<String, Any>
    ): OperationResult<SyncResult> {
        if (token.isBlank()) {
            return OperationResult.Failure("缺少登录令牌")
        }
        if (module.isBlank()) {
            return OperationResult.Failure("模块标识不能为空")
        }
        val payloadJson = JSONObject()
        payload.forEach { (key, value) -> payloadJson.put(key, value) }
        val body = JSONObject()
            .put("module", module)
            .put("payload", payloadJson)
            .toString()
            .toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url(url("/sync/data"))
            .addHeader("Authorization", "Bearer $token")
            .post(body)
            .build()
        return executeRequest(request) { json ->
            SyncResult(
                recordId = json.getLong("record_id"),
                createdAt = json.getLong("created_at")
            )
        }
    }

    suspend fun backupData(token: String): OperationResult<BackupResult> {
        if (token.isBlank()) {
            return OperationResult.Failure("缺少登录令牌")
        }
        val request = Request.Builder()
            .url(url("/backup/data"))
            .addHeader("Authorization", "Bearer $token")
            .get()
            .build()
        return executeRequest(request) { json ->
            val items = json.optJSONArray("items") ?: JSONArray()
            BackupResult(count = items.length())
        }
    }

    suspend fun queryKg(token: String, keyword: String): OperationResult<KgResult> {
        if (token.isBlank()) {
            return OperationResult.Failure("缺少登录令牌")
        }
        val encodedKeyword = URLEncoder.encode(keyword.trim(), StandardCharsets.UTF_8.toString())
        val request = Request.Builder()
            .url(url("/kg/query?keyword=$encodedKeyword"))
            .addHeader("Authorization", "Bearer $token")
            .get()
            .build()
        return executeRequest(request) { json ->
            val items = json.optJSONArray("results") ?: JSONArray()
            KgResult(count = items.length())
        }
    }

    suspend fun analyzeVision(
        token: String,
        module: String,
        imageUrl: String,
        question: String
    ): OperationResult<VisionResult> {
        if (token.isBlank()) {
            return OperationResult.Failure("缺少登录令牌")
        }
        if (!isLikelyValidImageUrl(imageUrl)) {
            return OperationResult.Failure("图片地址格式无效")
        }
        val body = JSONObject()
            .put("module", module)
            .put("image_url", imageUrl)
            .put("question", question)
            .toString()
            .toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url(url("/vision/analyze"))
            .addHeader("Authorization", "Bearer $token")
            .post(body)
            .build()
        return executeRequest(request) { json ->
            VisionResult(
                summary = json.optString("summary"),
                confidence = json.optInt("confidence", 0),
                provider = json.optString("provider", "doubao")
            )
        }
    }

    suspend fun checkHealth(): OperationResult<CloudHealthResult> {
        val request = Request.Builder()
            .url(url(""))
            .get()
            .build()
        return withContext(Dispatchers.IO) {
            var lastError: Exception? = null
            repeat(RETRY_COUNT + 1) { attempt ->
                try {
                    client.newCall(request).execute().use { response ->
                        val body = response.body?.string().orEmpty()
                        val reachable = response.isSuccessful || response.code in setOf(401, 403, 404, 405)
                        if (reachable) {
                            return@withContext OperationResult.Success(
                                CloudHealthResult(
                                    reachable = true,
                                    statusCode = response.code,
                                    message = if (body.isBlank()) "服务可达" else body.take(80)
                                )
                            )
                        }
                        if (response.code >= 500 && attempt < RETRY_COUNT) {
                            delay(RETRY_DELAY_MS * (attempt + 1))
                        } else {
                            return@withContext OperationResult.Failure("健康检查失败:${response.code} ${body.take(100)}")
                        }
                    }
                } catch (exception: Exception) {
                    lastError = exception
                    if (attempt < RETRY_COUNT) {
                        delay(RETRY_DELAY_MS * (attempt + 1))
                    }
                }
            }
            OperationResult.Failure("健康检查异常:${lastError?.message}")
        }
    }

    private fun url(path: String): String {
        val trimmed = baseUrl.trimEnd('/')
        if (path.isBlank()) return trimmed
        return if (path.startsWith("/")) "$trimmed$path" else "$trimmed/$path"
    }

    private suspend fun executeToken(request: Request): OperationResult<TokenResult> {
        return executeRequest(request) { json ->
            TokenResult(
                token = json.getString("token"),
                expiresAt = json.getLong("expires_at")
            )
        }
    }

    private suspend fun <T> executeRequest(
        request: Request,
        parser: (JSONObject) -> T
    ): OperationResult<T> {
        return withContext(Dispatchers.IO) {
            var lastError: Exception? = null
            repeat(RETRY_COUNT + 1) { attempt ->
                try {
                    client.newCall(request).execute().use { response ->
                        val body = response.body?.string().orEmpty()
                        if (!response.isSuccessful) {
                            if (response.code >= 500 && attempt < RETRY_COUNT) {
                                delay(RETRY_DELAY_MS * (attempt + 1))
                                return@use
                            }
                            return@withContext OperationResult.Failure("请求失败:${response.code} $body")
                        }
                        val json = JSONObject(body)
                        return@withContext OperationResult.Success(parser(json))
                    }
                } catch (exception: Exception) {
                    lastError = exception
                    if (attempt < RETRY_COUNT) {
                        delay(RETRY_DELAY_MS * (attempt + 1))
                    }
                }
            }
            OperationResult.Failure("网络异常:${lastError?.message}", lastError)
        }
    }

    companion object {
        const val RETRY_COUNT = 2
        const val RETRY_DELAY_MS = 350L

        fun isLikelyValidBaseUrl(value: String): Boolean {
            return try {
                val uri = URI(value.trim())
                (uri.scheme == "http" || uri.scheme == "https") && !uri.host.isNullOrBlank()
            } catch (_: Exception) {
                false
            }
        }

        fun isLikelyValidImageUrl(value: String): Boolean {
            return isLikelyValidBaseUrl(value)
        }

        fun calculateSuccessRate(successCount: Int, failureCount: Int): Int {
            val total = successCount + failureCount
            if (total <= 0) return 0
            return (successCount * 100) / total
        }
    }
}
