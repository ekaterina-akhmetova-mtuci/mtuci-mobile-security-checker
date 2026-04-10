package com.example.myapplication.security

import android.content.Context
import android.net.wifi.WifiConfiguration
import android.net.wifi.WifiManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Класс для проверки защиты WiFi (проверяем сохранённые сети на тип security).
class WifiSecurityCheck : SecurityCheck {
    override suspend fun run(context: Context): SecurityResult = withContext(Dispatchers.IO) {
        val wifiManager =
            context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager  // Менеджер WiFi.
        val configuredNetworks =
            wifiManager.configuredNetworks ?: emptyList()  // Получаем список сохранённых сетей.
        val insecureNetworks =
            configuredNetworks.count { config ->  // count — считаем сети без защиты.
                config.allowedKeyManagement.get(WifiConfiguration.KeyMgmt.NONE)  // NONE значит без пароля (open).
            }
        val status =
            if (insecureNetworks > 0) Status.WARN else Status.OK  // Есть открытые сети — WARN.
        val details = "Открытых WiFi-сетей: $insecureNetworks (если >0 — предупреждение)"
        val recommendations = when (status) {
            Status.OK -> "Проблем нет. Используйте защищённые сети (WPA2/WPA3)."
            Status.WARN -> "Предупреждение. Подключитесь к сети с WPA2 или WPA3, избегайте открытых WiFi."
            Status.RISK -> "Риск отсутствует (не применимо)."
            Status.UNKNOWN -> "Неизвестно. Проверьте настройки WiFi вручную."
        }
        SecurityResult(status, details, recommendations)
    }
}