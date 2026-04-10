package com.example.myapplication.security

import android.content.Context
import android.provider.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UsbDebugCheck : SecurityCheck {
    override suspend fun run(context: Context): SecurityResult = withContext(Dispatchers.IO) {
        val usbDebugging = Settings.Secure.getInt(context.contentResolver, Settings.Global.ADB_ENABLED, 0) == 1
        val status = if (usbDebugging) Status.RISK else Status.OK
        val details = if (usbDebugging) "USB Debugging включён" else "USB Debugging выключен"
        val recommendations = when (status) {
            Status.OK -> "Проблем нет. Оставьте USB Debugging выключенным, если не требуется."
            Status.RISK -> "Высокий риск! Отключите USB Debugging в настройках > Для разработчиков."
            Status.WARN -> "Предупреждение отсутствует (не применимо)."
            Status.UNKNOWN -> "Неизвестно. Проверьте настройки разработчика вручную."
        }
        SecurityResult(status, details, recommendations)
    }
}