package com.tsrp.bank.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tsrp.bank.data.local.entity.AccountEntity
import com.tsrp.bank.data.local.entity.BeneficiaryEntity
import com.tsrp.bank.data.local.SettingsStore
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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TransferUiState(
    val accounts: List<AccountEntity> = emptyList(),
    val beneficiaries: List<BeneficiaryEntity> = emptyList(),
    val fromAccount: String? = null,
    val toAccount: String? = null,
    val amount: String = "",
    val note: String = "",
    val saveBeneficiary: Boolean = false,
    val beneficiaryName: String = "",
    val isLoading: Boolean = false,
    val message: String? = null,
    val success: Boolean = false,
)

@HiltViewModel
class TransferViewModel @Inject constructor(
    private val bank: BankRepository,
    private val settings: SettingsStore,
) : ViewModel() {

    private val _state = MutableStateFlow(TransferUiState())
    val state: StateFlow<TransferUiState> = _state.asStateFlowForRead()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val data: StateFlow<Pair<List<AccountEntity>, List<BeneficiaryEntity>>> =
        settings.loggedInUser.flatMapLatest { u ->
            if (u == null) flowOf(Pair(emptyList(), emptyList()))
            else combine(bank.observeAccountsFor(u), bank.observeBeneficiariesFor(u)) { a, b -> a to b }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Pair(emptyList(), emptyList()))

    fun setFrom(acc: String) = _state.update { it.copy(fromAccount = acc, message = null) }
    fun setTo(acc: String) = _state.update { it.copy(toAccount = acc, message = null) }
    fun setAmount(v: String) = _state.update { it.copy(amount = v.filter { c -> c.isDigit() || c == '.' }, message = null) }
    fun setNote(v: String) = _state.update { it.copy(note = v) }
    fun setSaveBeneficiary(v: Boolean) = _state.update { it.copy(saveBeneficiary = v) }
    fun setBeneficiaryName(v: String) = _state.update { it.copy(beneficiaryName = v) }

    fun saveBeneficiaryPublic(name: String, accountNumber: String, bankName: String, nickname: String?) {
        viewModelScope.launch {
            bank.saveBeneficiary(name, accountNumber, bankName, nickname)
        }
    }

    fun deleteBeneficiary(b: com.tsrp.bank.data.local.entity.BeneficiaryEntity) {
        viewModelScope.launch { bank.deleteBeneficiary(b) }
    }

    fun transfer() {
        val s = _state.value
        val from = s.fromAccount
        val to = s.toAccount
        val amount = s.amount.toDoubleOrNull() ?: 0.0
        if (from.isNullOrBlank() || to.isNullOrBlank() || amount <= 0.0) {
            _state.update { it.copy(message = "Please complete all required fields") }
            return
        }
        if (from == to) {
            _state.update { it.copy(message = "From and To accounts cannot be the same") }
            return
        }
        _state.update { it.copy(isLoading = true, message = null) }
        viewModelScope.launch {
            val ok = bank.transfer(
                fromAccount = from,
                toAccount = to,
                amount = amount,
                note = s.note.takeIf { it.isNotBlank() },
                saveBeneficiary = s.saveBeneficiary,
                beneficiaryName = s.beneficiaryName.takeIf { it.isNotBlank() },
            )
            if (ok) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        success = true,
                        amount = "", note = "",
                        saveBeneficiary = false, beneficiaryName = "",
                    )
                }
            } else {
                _state.update { it.copy(isLoading = false, message = "Insufficient balance or invalid accounts") }
            }
        }
    }

    private fun <T> MutableStateFlow<T>.asStateFlowForRead(): StateFlow<T> = this
}