package com.example.myapplication.security
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
class UnknownSourcesCheck : SecurityCheck {
    override suspend fun run(context: Context): SecurityResult = withContext(Dispatchers.IO) {
        val packageManager = context.packageManager
        val unknownSourcesEnabled = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            packageManager.canRequestPackageInstalls()
        } else {
            Settings.Secure.getInt(
                context.contentResolver,
                Settings.Secure.INSTALL_NON_MARKET_APPS,
                0
            ) == 1
        }
        val status = if (unknownSourcesEnabled) Status.RISK else Status.OK
        val details = if (unknownSourcesEnabled)
            "Установка из неизвестных источников разрешена"
        else
            "Установка из неизвестных источников запрещена"
        val recommendations = when (status) {
            Status.OK -> "Проблем нет. Оставьте опцию выключенной."
            Status.RISK -> "Высокий риск! Отключите установку из неизвестных источников в настройках безопасности."
            Status.WARN -> "Предупреждение отсутствует (не применимо)."
            Status.UNKNOWN -> "Неизвестно. Проверьте настройки установки приложений вручную."
        }
        SecurityResult(status, details, recommendations)
    }
}