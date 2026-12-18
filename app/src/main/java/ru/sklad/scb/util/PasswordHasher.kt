package ru.sklad.scb.util

import java.security.MessageDigest

/** Хеширование паролей SHA-256 — так же, как в десктопном приложении. */
object PasswordHasher {
    fun hash(password: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(password.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}
