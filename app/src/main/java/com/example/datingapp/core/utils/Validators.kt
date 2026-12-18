package com.example.datingapp.core.utils

object Validators {
    private val emailRegex = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    fun email(value: String): String? {
        val v = value.trim()
        if (v.isEmpty()) return "Введіть email"
        if (!emailRegex.matches(v)) return "Некоректний email"
        return null
    }

    fun password(value: String): String? =
        if (value.length < 6) "Пароль — мінімум 6 символів" else null

    fun required(value: String): String? =
        if (value.isBlank()) "Обовʼязкове поле" else null
}
