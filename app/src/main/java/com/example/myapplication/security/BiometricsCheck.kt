package com.example.myapplication.security

import android.content.Context
import androidx.biometric.BiometricManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BiometricsCheck : SecurityCheck {
    override suspend fun run(context: Context): SecurityResult = withContext(Dispatchers.IO) {
        val biometricManager = BiometricManager.from(context)
        val canAuthenticate = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS
        val status = if (canAuthenticate) Status.OK else Status.WARN
        //val status = Status.OK
        val details = if (canAuthenticate) "Биометрия доступна" else "Биометрия не настроена"
        val recommendations = when (status) {
            Status.OK -> "Проблем нет. Продолжайте использовать биометрию."
            Status.WARN -> "Предупреждение. Настройте отпечаток пальца или распознавание лица в настройках безопасности."
            Status.RISK -> "Риск отсутствует (не применимо)."
            Status.UNKNOWN -> "Неизвестно. Проверьте настройки биометрии вручную."
        }
        SecurityResult(status, details, recommendations)
    }
}