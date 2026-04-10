package com.example.myapplication.security

import android.content.Context
import android.content.pm.PackageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InstalledSecurityAppsCheck : SecurityCheck {
    override suspend fun run(context: Context): SecurityResult = withContext(Dispatchers.IO) {
        val packageManager = context.packageManager
        val securityApps = mapOf(
            "com.bitdefender.security" to "Bitdefender Mobile Security",
            "com.avast.android.mobilesecurity" to "Avast Mobile Security",
            "com.symantec.mobilesecurity" to "Norton 360",
            "com.avg.antivirus" to "AVG AntiVirus",
            "com.eset.ems2.gp" to "ESET Mobile Security",
            "com.wsandroid.suite" to "Webroot SecureAnywhere",
            "com.kms.free" to "Kaspersky Mobile Antivirus",
            "com.trendmicro.tmmspersonal" to "Trend Micro Mobile Security",
            "com.sophos.smsec" to "Sophos Intercept X for Mobile",
            "com.miui.securitycenter" to "MIUI Security",
            "com.drweb.pro" to "Dr.Web Security Space",
            "com.drweb" to "Dr.Web light"
        )
        val installedPackages = securityApps.keys.filter { pkg ->
            try {
                packageManager.getPackageInfo(pkg, PackageManager.MATCH_ALL)
                true
            } catch (e: PackageManager.NameNotFoundException) {
                false
            }
        }
        val installedNames = installedPackages.map { securityApps[it]!! }
        val status = if (installedNames.isNotEmpty()) Status.OK else Status.WARN
        val details = if (installedNames.isNotEmpty()) "Установленные СЗИ: ${installedNames.joinToString(", ")}" else "Нет известных антивирусов"
        val recommendations = when (status) {
            Status.OK -> "Проблем нет. Продолжайте использовать антивирус."
            Status.WARN -> "Предупреждение. Установите антивирус (например, Kaspersky, Avast) для защиты."
            Status.RISK -> "Риск отсутствует (не применимо)."
            Status.UNKNOWN -> "Неизвестно. Проверьте установленные приложения вручную."
        }
        SecurityResult(status, details, recommendations)
    }
}