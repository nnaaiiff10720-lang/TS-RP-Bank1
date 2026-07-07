package com.tsrp.bank.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tsrp.bank.data.local.entity.AccountEntity
import com.tsrp.bank.data.local.SettingsStore
import com.tsrp.bank.data.repository.BankRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class AccountsUiState(
    val accounts: List<AccountEntity> = emptyList(),
    val totalBalance: Double = 0.0,
)

@HiltViewModel
class AccountsViewModel @Inject constructor(
    private val bank: BankRepository,
    private val settings: SettingsStore,
) : ViewModel() {

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val state: StateFlow<AccountsUiState> =
        settings.loggedInUser.flatMapLatest { u ->
            if (u == null) flowOf(AccountsUiState())
            else bank.observeAccountsFor(u).let { flow ->
                kotlinx.coroutines.flow.combine(flow, flowOf(Unit)) { list, _ ->
                    AccountsUiState(list, list.sumOf { it.balance })
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccountsUiState())
}