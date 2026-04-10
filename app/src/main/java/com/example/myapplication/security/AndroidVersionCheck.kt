package com.example.myapplication.security

import android.content.Context
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidVersionCheck : SecurityCheck {
    override suspend fun run(context: Context): SecurityResult = withContext(Dispatchers.IO) {
        val isUpdated = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE  // Android 15 (API 36)
        val status = if (isUpdated) Status.OK else Status.WARN
        val details = "Версия Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
        val recommendations = when (status) {
            Status.OK -> "Проблем нет. Ваша версия Android актуальна."
            Status.WARN -> "Предупреждение. Обновите Android до последней версии в настройках для безопасности."
            Status.RISK -> "Риск отсутствует (не применимо)."
            Status.UNKNOWN -> "Неизвестно. Проверьте версию вручную в настройках."
        }
        SecurityResult(status, details, recommendations)
    }
}