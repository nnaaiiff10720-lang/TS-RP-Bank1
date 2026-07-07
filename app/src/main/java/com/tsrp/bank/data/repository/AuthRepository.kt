package com.tsrp.bank.data.repository

import com.tsrp.bank.data.local.SettingsStore
import com.tsrp.bank.data.local.dao.UserDao
import com.tsrp.bank.data.local.entity.UserEntity
import com.tsrp.bank.security.PasswordHasher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

sealed class LoginResult {
    data class Success(val user: UserEntity) : LoginResult()
    data object InvalidCredentials : LoginResult()
    data object UserNotFound : LoginResult()
}

@Singleton
class AuthRepository @Inject constructor(
    private val userDao: UserDao,
    private val settings: SettingsStore,
    private val hasher: PasswordHasher,
) {

    /** First-launch seeding so the demo app is usable without a backend. */
    suspend fun ensureSeedData() {
        if (userDao.findByUsername("demo") == null) {
            val user = UserEntity(
                username = "demo",
                passwordHash = hasher.hash("1234"),
                fullName = "Ahmed Al-Faisal",
                email = "demo@tsrp-bank.com",
                phone = "+966500000000",
                accountNumber = "TS-1000-0001",
            )
            userDao.upsert(user)
        }
    }

    suspend fun login(username: String, password: String): LoginResult {
        val user = userDao.findByUsername(username.trim())
            ?: return LoginResult.UserNotFound
        val ok = hasher.verify(password, user.passwordHash)
        return if (ok) {
            settings.setSession(
                token = "local-session-${System.currentTimeMillis()}",
                username = user.username
            )
            settings.touchActivity(System.currentTimeMillis())
            LoginResult.Success(user)
        } else LoginResult.InvalidCredentials
    }

    suspend fun logout() = settings.clearSession()

    suspend fun changePassword(current: String, new: String): Boolean {
        val username = settings.loggedInUser.first() ?: return false
        val user = userDao.findByUsername(username) ?: return false
        if (!hasher.verify(current, user.passwordHash)) return false
        userDao.update(user.copy(passwordHash = hasher.hash(new)))
        return true
    }

    suspend fun updateProfile(fullName: String, email: String, phone: String) {
        val username = settings.loggedInUser.first() ?: return
        val user = userDao.findByUsername(username) ?: return
        userDao.update(user.copy(fullName = fullName, email = email, phone = phone))
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeUser(): Flow<UserEntity?> = settings.loggedInUser.flatMapLatest { name ->
        if (name == null) flowOf(null) else flow { emit(userDao.findByUsername(name)) }
    }
}