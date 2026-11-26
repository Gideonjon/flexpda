package com.flexplus.pda.ui.auth

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.flexplus.pda.R
import com.flexplus.pda.flexApp
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val loading: Boolean = false,
    @StringRes val idError: Int? = null,
    @StringRes val passwordError: Int? = null,
)

sealed interface LoginEvent {
    data object Success : LoginEvent
    data class Failure(val message: String) : LoginEvent
}

/** Shared validation + loading/event plumbing for both login steps. */
abstract class BaseLoginViewModel(app: Application) : AndroidViewModel(app) {

    protected val session = app.flexApp.session
    protected val auth = app.flexApp.authRepository

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    private val _events = Channel<LoginEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun clearIdError() = _state.update { it.copy(idError = null) }
    fun clearPasswordError() = _state.update { it.copy(passwordError = null) }

    protected fun submit(
        id: String,
        password: String,
        @StringRes missingIdError: Int,
        call: suspend (id: String) -> Result<Unit>,
    ) {
        if (_state.value.loading) return
        val trimmedId = id.trim()
        val idError = if (trimmedId.isEmpty()) missingIdError else null
        val passwordError = when {
            password.isEmpty() -> R.string.error_password_required
            password.length < MIN_PASSWORD -> R.string.error_password_short
            else -> null
        }
        if (idError != null || passwordError != null) {
            _state.update { it.copy(idError = idError, passwordError = passwordError) }
            return
        }

        viewModelScope.launch {
            _state.update { LoginUiState(loading = true) }
            call(trimmedId)
                .onSuccess { _events.send(LoginEvent.Success) }
                .onFailure { error ->
                    _events.send(
                        LoginEvent.Failure(
                            error.message ?: getApplication<Application>().getString(R.string.error_invalid_credentials)
                        )
                    )
                }
            _state.update { it.copy(loading = false) }
        }
    }

    private companion object {
        const val MIN_PASSWORD = 4
    }
}

class ServerLoginViewModel(app: Application) : BaseLoginViewModel(app) {

    val lastServer: String? get() = session.server

    fun connect(clientId: String, password: String, server: String) =
        submit(clientId, password, R.string.error_client_id_required) { id ->
            auth.connectClient(id, password, server)
        }
}

class UserLoginViewModel(app: Application) : BaseLoginViewModel(app) {

    val clientId: String? get() = session.clientId
    val server: String? get() = session.server

    fun login(userId: String, password: String) =
        submit(userId, password, R.string.error_user_id_required) { id ->
            auth.login(id, password)
        }
}
