package ru.sklad.scb

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import ru.sklad.scb.util.Validator

/** Модульные тесты проверки вводимых данных. */
class ValidatorTest {

    @Test
    fun emptyLogin_returnsError() {
        assertEquals("Поле не может быть пустым", Validator.loginError(""))
        assertEquals("Поле не может быть пустым", Validator.loginError("   "))
    }

    @Test
    fun correctLogin_passes() {
        assertNull(Validator.loginError("meh1"))
    }

    @Test
    fun correctPassword_passes() {
        assertNull(Validator.passwordError("secret123"))
    }

    @Test
    fun shortPassword_returnsError() {
        assertNotNull(Validator.passwordError("12345"))
        assertEquals("Поле не может быть пустым", Validator.passwordError(""))
    }

    @Test
    fun wrongQuantity_returnsError() {
        assertNotNull(Validator.quantityError(""))
        assertNotNull(Validator.quantityError("abc"))
        assertNotNull(Validator.quantityError("0"))
        assertNotNull(Validator.quantityError("-5"))
    }

    @Test
    fun correctQuantity_passes() {
        assertNull(Validator.quantityError("10"))
        assertNull(Validator.quantityError("2,5"))
        assertEquals(2.5, Validator.parseNumber("2,5")!!, 0.0001)
        assertEquals(2.5, Validator.parseNumber(" 2.5 ")!!, 0.0001)
    }
}
