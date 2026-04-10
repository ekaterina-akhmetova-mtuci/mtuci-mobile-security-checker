package com.example.myapplication.security

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.NotificationManager
import android.content.Context
import android.view.accessibility.AccessibilityManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PrivilegedAccessesCheck : SecurityCheck {
    override suspend fun run(context: Context): SecurityResult = withContext(Dispatchers.IO) {
        val accessibilityManager = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val enabledServices = accessibilityManager.getEnabledAccessibilityServiceList(0)
        val accessibilityEnabled = enabledServices.isNotEmpty()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notificationListeners = notificationManager.activeNotifications
        val listenersEnabled = notificationListeners.isNotEmpty()

        val details = buildString {
            append("Службы доступности (функции для помощи людям с ограниченными возможностями, но могут быть использованы для шпионажа): ${if (accessibilityEnabled) "включены" else "выключены"}\n")
            append("Слушатели уведомлений (приложения, читающие все уведомления, могут собирать личные данные): ${if (listenersEnabled) "включены" else "выключены"}")
        }

        val status = if (accessibilityEnabled || listenersEnabled) Status.RISK else Status.OK
        val recommendations = when (status) {
            Status.OK -> "Проблем нет. Продолжайте мониторить доступы."
            Status.RISK -> "Высокий риск! Отключите ненужные службы в настройках > Доступность и Уведомления. Проверьте приложения с такими правами."
            Status.WARN -> "Предупреждение отсутствует (не применимо)."
            Status.UNKNOWN -> "Неизвестно. Проверьте настройки доступности и уведомлений вручную."
        }
        SecurityResult(status, details, recommendations)
    }
}