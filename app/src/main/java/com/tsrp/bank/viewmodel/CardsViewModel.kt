package com.tsrp.bank.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tsrp.bank.data.local.entity.CardEntity
import com.tsrp.bank.data.local.SettingsStore
import com.tsrp.bank.data.repository.BankRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CardsUiState(
    val cards: List<CardEntity> = emptyList(),
    val revealed: Set<String> = emptySet(),
    val pinDialogFor: String? = null,
)

@HiltViewModel
class CardsViewModel @Inject constructor(
    private val bank: BankRepository,
    private val settings: SettingsStore,
) : ViewModel() {

    private val revealed = MutableStateFlow<Set<String>>(emptySet())
    private val pinDialog = MutableStateFlow<String?>(null)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val state: StateFlow<CardsUiState> =
        settings.loggedInUser.flatMapLatest { u ->
            if (u == null) flowOf(CardsUiState())
            else combine(
                bank.observeCardsFor(u),
                revealed, pinDialog
            ) { cards, r, d -> CardsUiState(cards, r, d) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CardsUiState())

    fun toggleReveal(cardId: String) = revealed.update {
        if (cardId in it) it - cardId else it + cardId
    }

    fun toggleFrozen(cardId: String, freeze: Boolean) = viewModelScope.launch {
        bank.setCardFrozen(cardId, freeze)
    }

    fun openPinDialog(cardId: String) = pinDialog.update { cardId }
    fun closePinDialog() = pinDialog.update { null }

    fun submitPin(pin: String) {
        val cardId = pinDialog.value ?: return
        // In production: encrypt new PIN via Keystore and PUT to backend.
        pinDialog.update { null }
    }
}