package com.example.healthpilotaiapp.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.example.healthpilotaiapp.core.OperationResult
import java.security.KeyStore
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

// 本地加密存储实现，遵循端侧隐私保护要求
class EncryptedPrefsStorage(
    private val context: Context
) {
    private val prefs by lazy {
        context.getSharedPreferences("secure_prefs", Context.MODE_PRIVATE)
    }

    fun savePlainText(key: String, value: String): OperationResult<Unit> {
        return try {
            val encrypted = encrypt(value)
            prefs.edit().putString(key, encrypted).apply()
            OperationResult.Success(Unit)
        } catch (exception: Exception) {
            // 加密或写入失败时返回异常信息
            OperationResult.Failure("本地加密保存失败", exception)
        }
    }

    fun readPlainText(key: String): OperationResult<String> {
        return try {
            val encrypted = prefs.getString(key, "") ?: ""
            if (encrypted.isBlank()) {
                OperationResult.Failure("暂无本地数据")
            } else {
                OperationResult.Success(decrypt(encrypted))
            }
        } catch (exception: Exception) {
            // 解密或读取失败时返回异常信息
            OperationResult.Failure("本地解密读取失败", exception)
        }
    }

    fun readCipherTextLength(key: String): Int {
        return (prefs.getString(key, "") ?: "").length
    }

    fun appendAuditEvent(event: String): OperationResult<Unit> {
        val existing = readAuditPayloadOrEmpty()
        val payload = if (existing.isBlank()) event else "$existing\n$event"
        return when (val savePayload = savePlainText(AUDIT_PAYLOAD_KEY, payload)) {
            is OperationResult.Success -> {
                savePlainText(AUDIT_CHECKSUM_KEY, sha256(payload))
            }
            is OperationResult.Failure -> savePayload
        }
    }

    fun readAuditEvents(): OperationResult<List<String>> {
        return when (val payload = readPlainText(AUDIT_PAYLOAD_KEY)) {
            is OperationResult.Success -> {
                val lines = payload.data.lines().filter { it.isNotBlank() }
                OperationResult.Success(lines.reversed())
            }
            is OperationResult.Failure -> payload
        }
    }

    fun verifyAuditEventsIntegrity(): OperationResult<Boolean> {
        val payloadResult = readPlainText(AUDIT_PAYLOAD_KEY)
        val checksumResult = readPlainText(AUDIT_CHECKSUM_KEY)
        if (payloadResult is OperationResult.Failure) return payloadResult
        if (checksumResult is OperationResult.Failure) return checksumResult
        payloadResult as OperationResult.Success
        checksumResult as OperationResult.Success
        val expected = sha256(payloadResult.data)
        return OperationResult.Success(expected == checksumResult.data)
    }

    private fun readAuditPayloadOrEmpty(): String {
        val encrypted = prefs.getString(AUDIT_PAYLOAD_KEY, "") ?: ""
        return if (encrypted.isBlank()) "" else decrypt(encrypted)
    }

    private fun sha256(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val iv = cipher.iv
        val cipherText = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        val ivEncoded = Base64.encodeToString(iv, Base64.NO_WRAP)
        val cipherEncoded = Base64.encodeToString(cipherText, Base64.NO_WRAP)
        return "$ivEncoded:$cipherEncoded"
    }

    private fun decrypt(payload: String): String {
        val parts = payload.split(":")
        if (parts.size != 2) return ""
        val iv = Base64.decode(parts[0], Base64.NO_WRAP)
        val cipherBytes = Base64.decode(parts[1], Base64.NO_WRAP)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(128, iv))
        return String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null)
        if (existing is SecretKey) return existing
        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE
        )
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    private companion object {
        const val KEY_ALIAS = "healthpilot_aes_key"
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val AUDIT_PAYLOAD_KEY = "audit_payload"
        const val AUDIT_CHECKSUM_KEY = "audit_checksum"
    }
}
