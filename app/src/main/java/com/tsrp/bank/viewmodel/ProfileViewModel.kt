package com.tsrp.bank.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tsrp.bank.data.local.entity.UserEntity
import com.tsrp.bank.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val user: UserEntity? = null,
    val messageRes: Int? = null,
    val messageText: String? = null,
    val loggedOut: Boolean = false,
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val auth: AuthRepository,
) : ViewModel() {

    private val ephemeral = MutableStateFlow(Ephemeral())

    val state: StateFlow<ProfileUiState> = combine(
        auth.observeUser(), ephemeral
    ) { u, e ->
        ProfileUiState(
            user = u,
            messageRes = e.messageRes,
            messageText = e.messageText,
            loggedOut = e.loggedOut,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    fun saveProfile(fullName: String, email: String, phone: String) = viewModelScope.launch {
        auth.updateProfile(fullName, email, phone)
        ephemeral.update { it.copy(messageRes = null, messageText = "Saved") }
    }

    fun changePassword(current: String, new: String, confirm: String) = viewModelScope.launch {
        when {
            current.isBlank() || new.isBlank() || confirm.isBlank() ->
                ephemeral.update { it.copy(messageRes = com.tsrp.bank.R.string.common_required_fields) }
            new != confirm ->
                ephemeral.update { it.copy(messageText = "Passwords do not match") }
            new.length < 4 ->
                ephemeral.update { it.copy(messageText = "Password too short") }
            else -> {
                val ok = auth.changePassword(current, new)
                ephemeral.update {
                    if (ok) it.copy(messageRes = com.tsrp.bank.R.string.profile_pwd_updated)
                    else it.copy(messageText = "Current password incorrect")
                }
            }
        }
    }

    fun logout() = viewModelScope.launch {
        auth.logout()
        ephemeral.update { it.copy(loggedOut = true) }
    }

    fun consumeMessage() = ephemeral.update { it.copy(messageRes = null, messageText = null) }

    private data class Ephemeral(
        val messageRes: Int? = null,
        val messageText: String? = null,
        val loggedOut: Boolean = false,
    )
}