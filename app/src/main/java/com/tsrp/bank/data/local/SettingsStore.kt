package com.tsrp.bank.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.tsrp.bank.viewmodel.AppLanguage
import com.tsrp.bank.viewmodel.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "tsrp_settings")

class SettingsStore(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme_mode")
        val LANG = stringPreferencesKey("language")
        val REMEMBER_ME = booleanPreferencesKey("remember_me")
        val SAVED_USERNAME = stringPreferencesKey("saved_username")
        val SESSION_TOKEN = stringPreferencesKey("session_token")
        val LOGGED_IN_USER = stringPreferencesKey("logged_in_user")
        val LAST_ACTIVITY = stringPreferencesKey("last_activity_ts")
    }

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map {
        when (it[Keys.THEME]) {
            "LIGHT" -> ThemeMode.LIGHT
            "DARK" -> ThemeMode.DARK
            else -> ThemeMode.SYSTEM
        }
    }

    val language: Flow<AppLanguage> = context.dataStore.data.map {
        when (it[Keys.LANG]) {
            "AR" -> AppLanguage.AR
            else -> AppLanguage.EN
        }
    }

    val rememberMe: Flow<Boolean> = context.dataStore.data.map { it[Keys.REMEMBER_ME] ?: false }
    val savedUsername: Flow<String?> = context.dataStore.data.map { it[Keys.SAVED_USERNAME] }
    val sessionToken: Flow<String?> = context.dataStore.data.map { it[Keys.SESSION_TOKEN] }
    val loggedInUser: Flow<String?> = context.dataStore.data.map { it[Keys.LOGGED_IN_USER] }
    val lastActivity: Flow<Long> = context.dataStore.data.map { it[Keys.LAST_ACTIVITY]?.toLongOrNull() ?: 0L }

    suspend fun setTheme(mode: ThemeMode) = context.dataStore.edit {
        it[Keys.THEME] = when (mode) {
            ThemeMode.LIGHT -> "LIGHT"
            ThemeMode.DARK -> "DARK"
            ThemeMode.SYSTEM -> "SYSTEM"
        }
    }

    suspend fun setLanguage(lang: AppLanguage) = context.dataStore.edit {
        it[Keys.LANG] = if (lang == AppLanguage.AR) "AR" else "EN"
    }

    suspend fun setRememberMe(remember: Boolean, username: String?) = context.dataStore.edit {
        it[Keys.REMEMBER_ME] = remember
        if (remember && username != null) it[Keys.SAVED_USERNAME] = username
        else it.remove(Keys.SAVED_USERNAME)
    }

    suspend fun setSession(token: String?, username: String?) = context.dataStore.edit {
        if (token == null) it.remove(Keys.SESSION_TOKEN) else it[Keys.SESSION_TOKEN] = token
        if (username == null) it.remove(Keys.LOGGED_IN_USER) else it[Keys.LOGGED_IN_USER] = username
    }

    suspend fun touchActivity(ts: Long) = context.dataStore.edit {
        it[Keys.LAST_ACTIVITY] = ts.toString()
    }

    suspend fun clearSession() = context.dataStore.edit {
        it.remove(Keys.SESSION_TOKEN)
        it.remove(Keys.LOGGED_IN_USER)
    }

    /** Read first value of any flow (useful for one-shot checks). */
    private suspend fun <T> Flow<T>.firstValue(): T = first()
}