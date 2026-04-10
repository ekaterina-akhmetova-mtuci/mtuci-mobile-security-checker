package com.example.myapplication.security

import android.content.Context
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RootCheck : SecurityCheck {
    override suspend fun run(context: Context): SecurityResult = withContext(Dispatchers.IO) {
        val rooted = Build.TAGS?.contains("test-keys") ?: false
        val status = if (rooted) Status.RISK else Status.OK
        val details = if (rooted) "Root обнаружен" else "Root не найден"
        val recommendations = when (status) {
            Status.OK -> "Проблем нет. Избегайте установки root для безопасности."
            Status.RISK -> "Высокий риск! Удалите root через специализированные инструменты или используйте устройство без root."
            Status.WARN -> "Предупреждение отсутствует (не применимо)."
            Status.UNKNOWN -> "Неизвестно. Проверьте наличие root вручную с помощью приложений вроде Root Checker."
        }
        SecurityResult(status, details, recommendations)
    }
}