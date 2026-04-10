package com.example.myapplication.security

data class SecurityResult(
    val status: Status,
    val details: String,
    val recommendations: String = ""  // Новое поле для рекомендаций.
)