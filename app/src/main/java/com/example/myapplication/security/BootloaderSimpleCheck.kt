package com.example.myapplication.security

import android.content.Context
import com.google.android.gms.common.ConnectionResult  // Импорт для SUCCESS.
import com.google.android.gms.common.GoogleApiAvailability
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BootloaderSimpleCheck : SecurityCheck {
    override suspend fun run(context: Context): SecurityResult = withContext(Dispatchers.IO) {
        val googleApi = GoogleApiAvailability.getInstance()
        val hasPlayServices = googleApi.isGooglePlayServicesAvailable(context) == ConnectionResult.SUCCESS  // SUCCESS из ConnectionResult.
        val details = if (hasPlayServices) "Play Services есть (полная проверка — после публикации)" else "Play Services нет"
        val recommendations = if (hasPlayServices) "UNKNOWN: Публикуйте в Google Play для полной проверки." else "UNKNOWN: Установите Play Services."
        SecurityResult(Status.UNKNOWN, details, recommendations)
    }
}