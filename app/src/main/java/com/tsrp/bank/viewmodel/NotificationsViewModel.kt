package com.tsrp.bank.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tsrp.bank.data.local.entity.NotificationEntity
import com.tsrp.bank.data.local.SettingsStore
import com.tsrp.bank.data.repository.BankRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val bank: BankRepository,
    private val settings: SettingsStore,
) : ViewModel() {

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val items: StateFlow<List<NotificationEntity>> =
        settings.loggedInUser.flatMapLatest { u ->
            if (u == null) flowOf(emptyList()) else bank.observeNotificationsFor(u)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun markAllRead() = viewModelScope.launch {
        val u = settings.loggedInUser.first()
        bank.markAllNotificationsRead(u ?: return@launch)
    }
}