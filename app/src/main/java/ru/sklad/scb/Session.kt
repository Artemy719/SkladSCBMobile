package ru.sklad.scb

import ru.sklad.scb.data.User

/** Сведения о пользователе, выполнившем вход. */
object Session {
    var userId: Long = 0
        private set
    var fullName: String = ""
        private set

    val isLoggedIn: Boolean get() = userId != 0L

    fun start(user: User) {
        userId = user.id
        fullName = user.shortName()
    }

    fun clear() {
        userId = 0
        fullName = ""
    }
}
