package com.tsrp.bank.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tsrp.bank.data.repository.AuthRepository
import com.tsrp.bank.data.repository.LoginResult
import com.tsrp.bank.data.repository.BankRepository
import com.tsrp.bank.data.local.SettingsStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val rememberMe: Boolean = false,
    val isLoading: Boolean = false,
    val errorRes: Int? = null,
    val success: Boolean = false,
    val biometricAvailable: Boolean = false,
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val auth: AuthRepository,
    private val bank: BankRepository,
    private val settings: SettingsStore,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = settings.savedUsername.first()
            val remember = settings.rememberMe.first()
            _state.update { it.copy(username = saved.orEmpty(), rememberMe = remember) }
        }
    }

    fun onUsernameChange(v: String) = _state.update { it.copy(username = v, errorRes = null) }
    fun onPasswordChange(v: String) = _state.update { it.copy(password = v, errorRes = null) }
    fun onRememberToggle(v: Boolean) = _state.update { it.copy(rememberMe = v) }
    fun clearError() = _state.update { it.copy(errorRes = null) }

    fun submit(onSuccess: () -> Unit) {
        val s = _state.value
        if (s.username.isBlank() || s.password.isBlank()) {
            _state.update { it.copy(errorRes = com.tsrp.bank.R.string.login_error_empty) }
            return
        }
        _state.update { it.copy(isLoading = true, errorRes = null) }
        viewModelScope.launch {
            // ensure demo data exists once
            auth.ensureSeedData()
            val result = auth.login(s.username, s.password)
            when (result) {
                is LoginResult.Success -> {
                    bank.seedIfNeeded()
                    settings.setRememberMe(s.rememberMe, if (s.rememberMe) result.user.username else null)
                    _state.update { it.copy(isLoading = false, success = true) }
                    onSuccess()
                }
                LoginResult.InvalidCredentials ->
                    _state.update { it.copy(isLoading = false, errorRes = com.tsrp.bank.R.string.login_error_invalid) }
                LoginResult.UserNotFound ->
                    _state.update { it.copy(isLoading = false, errorRes = com.tsrp.bank.R.string.login_error_invalid) }
            }
        }
    }

    fun biometricLogin(onSuccess: () -> Unit) {
        // For demo: biometric acts as a quick re-auth without re-asking password.
        viewModelScope.launch {
            val saved = settings.savedUsername.first()
            val token = settings.sessionToken.first()
            if (!saved.isNullOrBlank() && !token.isNullOrBlank()) {
                _state.update { it.copy(success = true) }
                onSuccess()
            }
        }
    }
}