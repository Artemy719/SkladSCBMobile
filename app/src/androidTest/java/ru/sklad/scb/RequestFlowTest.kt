package ru.sklad.scb

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onData
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.hamcrest.Matchers.allOf
import org.hamcrest.Matchers.containsString
import org.hamcrest.Matchers.instanceOf
import org.hamcrest.Matchers.`is`
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import ru.sklad.scb.ui.login.LoginActivity

/**
 * Сквозной тест: вход → создание заявки → выход → повторный вход.
 * Проверяет, что заявка сохраняется в базе данных между сеансами.
 */
@RunWith(AndroidJUnit4::class)
class RequestFlowTest {

    @Before
    fun setUp() = Session.clear()

    @After
    fun tearDown() = Session.clear()

    private fun login() {
        onView(withId(R.id.etLogin)).perform(replaceText("meh1"))
        onView(withId(R.id.etPassword)).perform(replaceText("meh123"), closeSoftKeyboard())
        onView(withId(R.id.btnLogin)).perform(click())
        waitUntil { onView(withId(R.id.btnNewRequest)).check(matches(isDisplayed())) }
    }

    @Test
    fun loginAddRequestLogoutLogin_requestIsSaved() {
        // Уникальное количество, чтобы найти именно эту заявку в списке
        val quantity = (100..999).random()
        val expected = "Реле НМШ1-1440, $quantity шт"

        ActivityScenario.launch(LoginActivity::class.java).use {
            login()

            onView(withId(R.id.btnNewRequest)).perform(click())
            waitUntil {
                onView(withId(R.id.spMaterial)).perform(click())
                onData(allOf(`is`(instanceOf(String::class.java)), `is`("Реле НМШ1-1440"))).perform(click())
            }
            onView(withId(R.id.etQuantity)).perform(replaceText(quantity.toString()), closeSoftKeyboard())
            onView(withId(R.id.btnSave)).perform(click())
            onView(withText("Отправить")).inRoot(isDialog()).perform(click())

            waitUntil { onView(withId(R.id.btnMyRequests)).perform(click()) }
            waitUntil { onView(withText(containsString(expected))).check(matches(isDisplayed())) }
            pressBack()

            onView(withId(R.id.btnLogout)).perform(click())
            login()

            onView(withId(R.id.btnMyRequests)).perform(click())
            waitUntil { onView(withText(containsString(expected))).check(matches(isDisplayed())) }
        }
    }
}
