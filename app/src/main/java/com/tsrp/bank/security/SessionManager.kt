package com.tsrp.bank.security

import com.tsrp.bank.data.local.SettingsStore
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Idle-timeout manager. Each user action calls [touch]; expired sessions are
 * detected via [isExpired].
 */
@Singleton
class SessionManager @Inject constructor(
    private val settings: SettingsStore,
) {
    companion object {
        const val IDLE_TIMEOUT_MS = 5L * 60 * 1000 // 5 minutes
    }

    suspend fun touch() = settings.touchActivity(System.currentTimeMillis())

    suspend fun isExpired(): Boolean {
        val last = settings.lastActivity.first()
        if (last == 0L) return false
        return System.currentTimeMillis() - last > IDLE_TIMEOUT_MS
    }

    suspend fun clear() = settings.clearSession()
}