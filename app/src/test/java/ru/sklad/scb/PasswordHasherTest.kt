package ru.sklad.scb

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import ru.sklad.scb.util.PasswordHasher

/** Модульные тесты хеширования паролей. */
class PasswordHasherTest {

    @Test
    fun hash_matchesSha256() {
        assertEquals(
            "6696cca44fdd34dbd3657436c41c093fbf993ff028fbce61f51e24072761c5f2",
            PasswordHasher.hash("meh123")
        )
    }

    @Test
    fun differentPasswords_haveDifferentHashes() {
        assertNotEquals(PasswordHasher.hash("meh123"), PasswordHasher.hash("meh124"))
        assertEquals(64, PasswordHasher.hash("любой пароль").length)
    }
}
