package ru.sklad.scb

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import ru.sklad.scb.ui.login.LoginActivity
import ru.sklad.scb.ui.main.MainActivity

/** UI-тесты экрана входа (Espresso). */
@RunWith(AndroidJUnit4::class)
class LoginActivityTest {

    @Before
    fun setUp() {
        Session.clear()
        Intents.init()
    }

    @After
    fun tearDown() {
        Intents.release()
        Session.clear()
    }

    private fun enter(login: String, password: String) {
        onView(withId(R.id.etLogin)).perform(replaceText(login))
        onView(withId(R.id.etPassword)).perform(replaceText(password), closeSoftKeyboard())
        onView(withId(R.id.btnLogin)).perform(click())
    }

    @Test
    fun successfulLogin_opensMainScreen() {
        ActivityScenario.launch(LoginActivity::class.java).use {
            enter("meh1", "meh123")
            waitUntil { intended(hasComponent(MainActivity::class.java.name)) }
        }
    }

    @Test
    fun wrongPassword_showsError() {
        ActivityScenario.launch(LoginActivity::class.java).use {
            enter("meh1", "wrongpass")
            waitUntil { onView(withText("Неверный логин или пароль.")).check(matches(isDisplayed())) }
            assertFalse(Session.isLoggedIn)
        }
    }

    @Test
    fun emptyLogin_showsFieldError() {
        ActivityScenario.launch(LoginActivity::class.java).use {
            enter("", "meh123")
            onView(withText("Поле не может быть пустым")).check(matches(isDisplayed()))
            assertFalse(Session.isLoggedIn)
        }
    }
}
