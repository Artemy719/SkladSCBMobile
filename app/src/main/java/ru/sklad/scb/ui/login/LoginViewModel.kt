package ru.sklad.scb.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ru.sklad.scb.Session
import ru.sklad.scb.data.Roles
import ru.sklad.scb.data.SkladRepository
import ru.sklad.scb.util.PasswordHasher
import ru.sklad.scb.util.Validator

/** Состояние экрана входа. */
sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class InvalidInput(val loginError: String?, val passwordError: String?) : LoginState()
    data class Error(val message: String) : LoginState()
    object Success : LoginState()
}

/** Логика экрана входа: проверка полей, логина, пароля и роли пользователя. */
class LoginViewModel(private val repository: SkladRepository) : ViewModel() {

    private val _state = MutableLiveData<LoginState>(LoginState.Idle)
    val state: LiveData<LoginState> = _state

    fun login(login: String, password: String) {
        val loginError = Validator.loginError(login)
        val passwordError = Validator.passwordError(password)
        if (loginError != null || passwordError != null) {
            _state.value = LoginState.InvalidInput(loginError, passwordError)
            return
        }

        _state.value = LoginState.Loading
        viewModelScope.launch {
            val user = repository.findUser(login.trim())
            _state.value = when {
                user == null || user.passwordHash != PasswordHasher.hash(password) ->
                    LoginState.Error("Неверный логин или пароль.")
                user.isBlocked ->
                    LoginState.Error("Учётная запись заблокирована. Обратитесь к администратору.")
                user.role != Roles.MECHANIC ->
                    LoginState.Error("Мобильное приложение предназначено для электромехаников. " +
                        "Кладовщик и администратор работают в десктопном приложении.")
                else -> {
                    Session.start(user)
                    LoginState.Success
                }
            }
        }
    }

    /** Вызывается экраном после того, как сообщение показано. */
    fun onStateHandled() {
        _state.value = LoginState.Idle
    }
}
