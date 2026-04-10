package com.example.myapplication.security

import android.content.Context

interface SecurityCheck {
    suspend fun run(context: Context): SecurityResult
}
enum class Status { OK, RISK, WARN, UNKNOWN }