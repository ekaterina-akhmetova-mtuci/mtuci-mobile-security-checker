package com.example.myapplication.security

import android.content.Context
import android.os.Build
import androidx.core.content.getSystemService
import android.app.admin.DevicePolicyManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class EncryptionCheck : SecurityCheck {
    override suspend fun run(context: Context): SecurityResult = withContext(Dispatchers.IO) {
        val devicePolicyManager = context.getSystemService<DevicePolicyManager>()
        if (devicePolicyManager == null) {
            return@withContext SecurityResult(
                status = Status.UNKNOWN,
                details = "Не удалось получить DevicePolicyManager",
                recommendations = "Неизвестно. Проверьте настройки устройства вручную."
            )
        }

        // Check encryption status for supported API levels
        val encryptionStatus = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            devicePolicyManager.getStorageEncryptionStatus()
        } else {
            DevicePolicyManager.ENCRYPTION_STATUS_UNSUPPORTED
        }

        // Determine if storage is encrypted
        val isEncrypted = when (encryptionStatus) {
            DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE,
            DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE_DEFAULT_KEY,
            DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE_PER_USER -> true
            else -> false
        }

        // Provide detailed status information
        val details = when (encryptionStatus) {
            DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE -> "Хранилище зашифровано (полное шифрование диска)"
            DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE_DEFAULT_KEY -> "Хранилище зашифровано (файловое шифрование)"
            DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE_PER_USER -> "Хранилище зашифровано (шифрование для пользователя)"
            DevicePolicyManager.ENCRYPTION_STATUS_INACTIVE -> "Хранилище не зашифровано"
            DevicePolicyManager.ENCRYPTION_STATUS_UNSUPPORTED -> "Шифрование не поддерживается устройством"
            DevicePolicyManager.ENCRYPTION_STATUS_ACTIVATING -> "Хранилище в процессе шифрования"
            else -> "Неизвестный статус шифрования"
        }

        val status = when (encryptionStatus) {
            DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE,
            DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE_DEFAULT_KEY,
            DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE_PER_USER -> Status.OK
            DevicePolicyManager.ENCRYPTION_STATUS_ACTIVATING -> Status.WARN
            else -> Status.RISK
        }

        val recommendations = when (status) {
            Status.OK -> "Проблем нет. Хранилище зашифровано."
            Status.WARN -> "Шифрование в процессе. Дождитесь завершения и проверьте снова."
            Status.RISK -> "Высокий риск! Включите шифрование в настройках безопасности или через MDM."
            Status.UNKNOWN -> "Неизвестно. Проверьте статус шифрования через настройки устройства."
        }

        SecurityResult(status, details, recommendations)
    }
}