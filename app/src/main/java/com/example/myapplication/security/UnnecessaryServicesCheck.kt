package com.example.myapplication.security

import android.bluetooth.BluetoothAdapter
import android.content.Context
import android.location.LocationManager
import android.net.wifi.WifiManager
import android.os.Build
import androidx.annotation.RequiresApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.lang.reflect.Method

class UnnecessaryServicesCheck : SecurityCheck {
    @RequiresApi(Build.VERSION_CODES.P)
    override suspend fun run(context: Context): SecurityResult = withContext(Dispatchers.IO) {
        val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
        val bluetoothEnabled = bluetoothAdapter?.isEnabled ?: false

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val locationEnabled = locationManager.isLocationEnabled

        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val wifiState = wifiManager.wifiState == WifiManager.WIFI_STATE_ENABLED
        val connected = wifiManager.connectionInfo != null && wifiManager.connectionInfo.networkId != -1 // Улучшенная проверка hotspot через рефлексию (если доступно).
        val hotspotEnabled = try {
            val method: Method = wifiManager.javaClass.getDeclaredMethod("isWifiApEnabled")
            method.isAccessible = true
            val isHotspotOn = method.invoke(wifiManager) as Boolean
            isHotspotOn && !connected  // Дополнительное условие: нет подключения.
        } catch (e: Exception) {
            false  // Если метод недоступен, считаем hotspot выключенным.
        }

        val enabledServices = mutableListOf<String>()
        if (bluetoothEnabled) enabledServices.add("Bluetooth")
        if (locationEnabled) enabledServices.add("геопозицию")
        if (hotspotEnabled) enabledServices.add("точку доступа")

        val enabledCount = enabledServices.size
        val status = when {
            enabledCount >= 3 -> Status.RISK
            (enabledCount > 0)&& (enabledCount < 3) -> Status.WARN
            else -> Status.OK
        }

        val details = buildString {
            append("Bluetooth: ${if (bluetoothEnabled) "включен${if (enabledCount < 3) " (предупреждение)" else ""}" else "выключен"}\n")
            append("Геопозиция: ${if (locationEnabled) "включена${if (enabledCount < 3) " (предупреждение)" else ""}" else "выключена"}\n")
            append("Точка доступа Wifi: ${if (hotspotEnabled) "включена${if (enabledCount < 3) " (предупреждение)" else ""}" else "выключена"} ")
        }

        val recommendations = when (status) {
            Status.OK -> "Проблем нет. Все ненужные сервисы выключены."
            Status.WARN -> "Предупреждение. Отключите ${enabledServices.joinToString(", ")} в настройках."
            Status.RISK -> "Критический риск! Отключите ${enabledServices.joinToString(", ")} в настройках."
            Status.UNKNOWN -> "Неизвестно. Проверьте статус сервисов вручную."
        }
        SecurityResult(status, details, recommendations)
    }
}