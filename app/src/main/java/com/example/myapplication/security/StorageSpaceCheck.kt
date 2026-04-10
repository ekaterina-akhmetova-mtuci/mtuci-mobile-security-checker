package com.example.myapplication.security

import android.content.Context
import android.os.Environment
import android.os.StatFs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Класс для проверки свободной памяти устройства (внутреннее хранилище).
class StorageSpaceCheck : SecurityCheck {
    override suspend fun run(context: Context): SecurityResult = withContext(Dispatchers.IO) {
        val path = Environment.getDataDirectory() // Путь к внутреннему хранилищу.
        val statFs = StatFs(path.path) // Получаем статистику файловой системы.
        val totalBytes = statFs.blockCountLong * statFs.blockSizeLong // Общий объём.
        val freeBytes = statFs.availableBlocksLong * statFs.blockSizeLong // Свободно.
        val freePercent = (freeBytes.toDouble() / totalBytes.toDouble()) * 100 // Процент свободно.

        val status = when {
            freePercent < 5 -> Status.RISK // Менее 5% — RISK.
            freePercent < 20 -> Status.WARN // Менее 20% — WARN.
            else -> Status.OK
        }

        val details = when (status) {
            Status.RISK -> "Критически мало места: ${freePercent.toInt()}% свободно (риск потери данных!)"
            Status.WARN -> "Мало места: ${freePercent.toInt()}% свободно (рекомендация: освободите место)"
            else -> "Достаточно места: ${freePercent.toInt()}% свободно"
        }
        val recommendations = when (status) {
            Status.OK -> "Проблем нет. Продолжайте пользоваться."
            Status.RISK -> "Высокий риск! Срочно очистите память устройства!"
            Status.WARN -> "Предупреждение, не заполняйте память устройства и удалите ненужные файлы."
            Status.UNKNOWN -> "Неизвестно. Проверьте настройки памяти вручную."
        }
        SecurityResult(status, details,recommendations)
    }
}