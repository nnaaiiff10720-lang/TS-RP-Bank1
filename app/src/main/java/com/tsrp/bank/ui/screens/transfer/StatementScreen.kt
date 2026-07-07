package com.tsrp.bank.ui.screens.transfer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Login
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tsrp.bank.R
import com.tsrp.bank.data.local.SettingsStore
import com.tsrp.bank.data.local.entity.TransactionEntity
import com.tsrp.bank.data.local.entity.TransactionType
import com.tsrp.bank.data.repository.BankRepository
import com.tsrp.bank.ui.components.CardSurface
import com.tsrp.bank.ui.components.TopBar
import com.tsrp.bank.utils.Format
import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import javax.inject.Inject

@HiltViewModel
class StatementViewModel @Inject constructor(
    private val bank: BankRepository,
    private val settings: SettingsStore,
) : ViewModel() {

    private var accountNumber: String? = null
    private var accountFlow: kotlinx.coroutines.flow.MutableStateFlow<String?> = kotlinx.coroutines.flow.MutableStateFlow(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<Pair<List<TransactionEntity>, String?>> =
        accountFlow.flatMapLatest { acc ->
            if (acc == null) flowOf(Pair(emptyList<TransactionEntity>(), null))
            else {
                val u = settings.loggedInUser.first() ?: ""
                bank.observeTransactionsForAccount(u, acc).let { tx ->
                    kotlinx.coroutines.flow.combine(tx, flowOf(acc to Unit)) { list, _ ->
                        Pair(list, acc)
                    }
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Pair(emptyList(), null))

    fun setAccount(acc: String) {
        accountFlow.value = acc
        accountNumber = acc
    }
}

@Composable
fun StatementScreen(
    accountNumber: String,
    onBack: () -> Unit,
    vm: StatementViewModel = hiltViewModel(),
) {
    androidx.compose.runtime.LaunchedEffect(accountNumber) { vm.setAccount(accountNumber) }
    val (txs, _) by vm.state.collectAsState()

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopBar(title = stringResource(R.string.accounts_view_statement), onBack = onBack)

        CardSurface(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .fillMaxWidth(),
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Account", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                Text(accountNumber, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.size(8.dp))
                Text(
                    "${txs.size} transactions",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(txs, key = { it.id }) { tx -> TxRow(tx) }
        }
    }
}

@Composable
private fun TxRow(tx: TransactionEntity) {
    val isCredit = tx.type == TransactionType.CREDIT
    CardSurface(modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.foundation.layout.Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (isCredit) Color(0xFFC8E6C9) else Color(0xFFFFCDD2)
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (isCredit) Icons.Outlined.Login else Icons.Outlined.Logout,
                    contentDescription = null,
                    tint = if (isCredit) Color(0xFF2E7D32) else Color(0xFFC62828),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(tx.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    Format.fullDate(tx.timestamp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                )
            }
            Text(
                text = (if (isCredit) "+" else "−") + Format.money(tx.amount, tx.currency),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (isCredit) Color(0xFF2E7D32) else Color(0xFFC62828),
            )
        }
    }
}