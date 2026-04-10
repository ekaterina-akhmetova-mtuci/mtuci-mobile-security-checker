package com.example.myapplication.security

import android.content.Context
import android.os.Build
import androidx.core.content.getSystemService
import android.app.KeyguardManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ScreenLockCheck : SecurityCheck {
    override suspend fun run(context: Context): SecurityResult = withContext(Dispatchers.IO) {
        val keyguardManager = context.getSystemService<KeyguardManager>()
        val isSecure = keyguardManager?.isDeviceSecure ?: false
        val status = if (isSecure) Status.OK else Status.RISK
        val details = if (isSecure) "Блокировка экрана активна" else "Блокировка экрана отсутствует"
        val recommendations = when (status) {
            Status.OK -> "Проблем нет. Продолжайте использовать блокировку."
            Status.RISK -> "Высокий риск! Настройте PIN, пароль или графический ключ в настройках безопасности."
            Status.WARN -> "Предупреждение отсутствует (не применимо)."
            Status.UNKNOWN -> "Неизвестно. Проверьте настройки блокировки экрана вручную."
        }
        SecurityResult(status, details, recommendations)
    }
}