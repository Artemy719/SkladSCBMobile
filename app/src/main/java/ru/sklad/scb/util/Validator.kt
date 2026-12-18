package ru.sklad.scb.util

/** Проверка данных, вводимых пользователем. Возвращает текст ошибки или null. */
object Validator {

    const val MIN_PASSWORD_LENGTH = 6
    const val EMPTY_FIELD = "Поле не может быть пустым"

    fun loginError(login: String): String? =
        if (login.isBlank()) EMPTY_FIELD else null

    fun passwordError(password: String): String? = when {
        password.isEmpty() -> EMPTY_FIELD
        password.length < MIN_PASSWORD_LENGTH -> "Пароль должен содержать не менее $MIN_PASSWORD_LENGTH символов"
        else -> null
    }

    /** Разбор числа, введённого с запятой или с точкой. */
    fun parseNumber(text: String): Double? = text.trim().replace(',', '.').toDoubleOrNull()

    fun quantityError(text: String): String? {
        if (text.isBlank()) return "Укажите количество"
        val value = parseNumber(text) ?: return "Количество должно быть числом"
        if (value.isNaN() || value.isInfinite() || value <= 0) return "Количество должно быть больше нуля"
        return null
    }
}
