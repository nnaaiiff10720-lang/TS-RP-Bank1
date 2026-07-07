package com.tsrp.bank.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tsrp.bank.data.local.entity.AccountEntity
import com.tsrp.bank.data.local.entity.CardEntity
import com.tsrp.bank.data.local.entity.TransactionEntity
import com.tsrp.bank.data.local.entity.UserEntity
import com.tsrp.bank.data.local.SettingsStore
import com.tsrp.bank.data.repository.AuthRepository
import com.tsrp.bank.data.repository.BankRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HomeUiState(
    val user: UserEntity? = null,
    val accounts: List<AccountEntity> = emptyList(),
    val cards: List<CardEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val totalBalance: Double = 0.0,
    val hideBalance: Boolean = false,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val auth: AuthRepository,
    private val bank: BankRepository,
    private val settings: SettingsStore,
) : ViewModel() {

    private val hideBalance = MutableStateFlow(false)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val state: StateFlow<HomeUiState> = combine(
        auth.observeUser(),
        settings.loggedInUser,
        hideBalance,
    ) { user, username, hide -> Triple(user, username, hide) }
        .flatMapLatest { (_, username, hide) ->
            if (username == null) {
                flowOf(HomeUiState(hideBalance = hide))
            } else {
                combine(
                    bank.observeAccountsFor(username),
                    bank.observeCardsFor(username),
                    bank.observeTransactionsFor(username),
                ) { accs, cards, txs ->
                    HomeUiState(
                        user = user.takeIf { it?.username == username },
                        accounts = accs,
                        cards = cards,
                        transactions = txs,
                        totalBalance = accs.sumOf { it.balance },
                        hideBalance = hide,
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun toggleBalance() { hideBalance.value = !hideBalance.value }
}