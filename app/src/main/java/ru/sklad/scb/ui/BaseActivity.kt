package ru.sklad.scb.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import ru.sklad.scb.R
import ru.sklad.scb.Session
import ru.sklad.scb.SkladApp
import ru.sklad.scb.data.SkladRepository
import ru.sklad.scb.ui.login.LoginActivity

/**
 * Общий родитель экранов, доступных после входа.
 * Если пользователь не вошёл в систему, возвращает его на экран входа.
 */
abstract class BaseActivity : AppCompatActivity() {

    protected val repository: SkladRepository
        get() = (application as SkladApp).repository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!Session.isLoggedIn) {
            startActivity(
                Intent(this, LoginActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
            finish()
        }
    }

    /** Кнопка «Назад» в заголовке экрана. */
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    protected fun showMessage(text: String) {
        Snackbar.make(findViewById<View>(R.id.root), text, Snackbar.LENGTH_LONG).show()
    }
}
