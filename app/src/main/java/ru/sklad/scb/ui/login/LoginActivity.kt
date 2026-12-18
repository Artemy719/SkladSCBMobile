package ru.sklad.scb.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.ProgressBar
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import ru.sklad.scb.R
import ru.sklad.scb.SkladApp
import ru.sklad.scb.ui.VmFactory
import ru.sklad.scb.ui.main.MainActivity

/** Экран входа электромеханика. */
class LoginActivity : AppCompatActivity() {

    private val viewModel: LoginViewModel by viewModels {
        VmFactory { LoginViewModel((application as SkladApp).repository) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val tilLogin = findViewById<TextInputLayout>(R.id.tilLogin)
        val tilPassword = findViewById<TextInputLayout>(R.id.tilPassword)
        val etLogin = findViewById<TextInputEditText>(R.id.etLogin)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val progress = findViewById<ProgressBar>(R.id.progress)

        btnLogin.setOnClickListener {
            viewModel.login(etLogin.text.toString(), etPassword.text.toString())
        }
        etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                btnLogin.performClick()
                true
            } else false
        }
        // Подсветка ошибки снимается, как только пользователь начинает исправлять поле
        etLogin.doAfterTextChanged { tilLogin.error = null }
        etPassword.doAfterTextChanged { tilPassword.error = null }

        viewModel.state.observe(this) { state ->
            progress.isVisible = state is LoginState.Loading
            btnLogin.isEnabled = state !is LoginState.Loading
            when (state) {
                is LoginState.InvalidInput -> {
                    tilLogin.error = state.loginError
                    tilPassword.error = state.passwordError
                }
                is LoginState.Error -> {
                    etPassword.text?.clear()
                    Snackbar.make(findViewById<View>(R.id.root), state.message, Snackbar.LENGTH_LONG).show()
                    viewModel.onStateHandled()
                }
                LoginState.Success -> {
                    viewModel.onStateHandled()
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
                else -> Unit
            }
        }
    }
}
