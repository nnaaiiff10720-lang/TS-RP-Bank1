package com.tsrp.bank.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tsrp.bank.data.local.SettingsStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class AppLanguage { EN, AR }

data class AppSettingsState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.EN,
    val savedUsername: String? = null,
    val rememberMe: Boolean = false,
    val loggedInUser: String? = null,
)

@HiltViewModel
class AppSettingsViewModel @Inject constructor(
    private val settings: SettingsStore,
) : ViewModel() {

    val state: StateFlow<AppSettingsState> = combine(
        settings.themeMode,
        settings.language,
        settings.savedUsername,
        settings.rememberMe,
        settings.loggedInUser,
    ) { theme, lang, savedName, remember, logged ->
        AppSettingsState(theme, lang, savedName, remember, logged)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, AppSettingsState())

    fun setTheme(mode: ThemeMode) = viewModelScope.launch { settings.setTheme(mode) }
    fun setLanguage(lang: AppLanguage) = viewModelScope.launch { settings.setLanguage(lang) }
    fun setRememberMe(remember: Boolean, username: String?) = viewModelScope.launch {
        settings.setRememberMe(remember, username)
    }

    fun shouldSkipLogin(): Boolean {
        val s = state.value
        return s.rememberMe && !s.savedUsername.isNullOrBlank() && !s.loggedInUser.isNullOrBlank()
    }
}