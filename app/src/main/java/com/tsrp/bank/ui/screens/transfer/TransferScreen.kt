package com.tsrp.bank.ui.screens.transfer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tsrp.bank.R
import com.tsrp.bank.data.local.entity.AccountEntity
import com.tsrp.bank.ui.components.CardSurface
import com.tsrp.bank.ui.components.TopBar
import com.tsrp.bank.utils.Format
import com.tsrp.bank.viewmodel.TransferViewModel
import kotlinx.coroutines.delay

@Composable
fun TransferScreen(
    onBack: () -> Unit,
    onBeneficiaries: () -> Unit,
    vm: TransferViewModel = hiltViewModel(),
) {
    val state by vm.state.collectAsState()
    val data by vm.data.collectAsState()
    val (accounts, beneficiaries) = data
    var tab by remember { mutableIntStateOf(0) }

    LaunchedEffect(state.success) {
        if (state.success) {
            delay(1500)
            onBack()
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopBar(
            title = stringResource(R.string.transfer_title),
            onBack = onBack,
            actions = {
                TextButton(onClick = onBeneficiaries) {
                    Icon(Icons.Outlined.PersonAdd, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.transfer_select_beneficiary))
                }
            },
        )

        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text(stringResource(R.string.transfer_tab_internal)) })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text(stringResource(R.string.transfer_tab_beneficiary)) })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text(stringResource(R.string.transfer_tab_quick)) })
        }

        LazyColumn(
            Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                CardSurface(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(stringResource(R.string.transfer_from), style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(6.dp))
                        AccountDropdown(
                            accounts = accounts,
                            selected = state.fromAccount,
                            onSelect = vm::setFrom,
                        )
                        Spacer(Modifier.height(14.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(14.dp))

                        Text(stringResource(R.string.transfer_to), style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(6.dp))
                        if (tab == 1) {
                            AccountDropdown(
                                accounts = accounts.map {
                                    it.copy(label = it.label + " • " + it.accountNumber)
                                },
                                selected = state.toAccount,
                                onSelect = vm::setTo,
                                allowNone = true,
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = state.beneficiaryName,
                                onValueChange = vm::setBeneficiaryName,
                                label = { Text("Beneficiary name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        } else {
                            AccountDropdown(
                                accounts = accounts.filter { it.accountNumber != state.fromAccount },
                                selected = state.toAccount,
                                onSelect = vm::setTo,
                            )
                        }
                    }
                }
            }
            item {
                CardSurface(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        OutlinedTextField(
                            value = state.amount,
                            onValueChange = vm::setAmount,
                            label = { Text(stringResource(R.string.transfer_amount)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Next,
                            ),
                        )
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = state.note,
                            onValueChange = vm::setNote,
                            label = { Text(stringResource(R.string.transfer_note)) },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = state.saveBeneficiary,
                                onCheckedChange = vm::setSaveBeneficiary,
                                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
                            )
                            Text(stringResource(R.string.transfer_save_beneficiary))
                        }
                    }
                }
            }
            item {
                Button(
                    onClick = { vm.transfer() },
                    enabled = !state.isLoading,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Icon(Icons.Outlined.SwapHoriz, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.transfer_confirm), fontWeight = FontWeight.SemiBold)
                }
                AnimatedVisibility(visible = state.message != null, enter = fadeIn(), exit = fadeOut()) {
                    Text(
                        text = state.message.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
            item {
                AnimatedVisibility(visible = state.success, enter = fadeIn(), exit = fadeOut()) {
                    CardSurface(modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.transfer_success), color = Color(0xFF2E7D32))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountDropdown(
    accounts: List<AccountEntity>,
    selected: String?,
    onSelect: (String) -> Unit,
    allowNone: Boolean = false,
) {
    var expanded by remember { mutableStateOf(false) }
    val current = accounts.firstOrNull { it.accountNumber == selected }
    Box {
        CardSurface(
            modifier = Modifier.fillMaxWidth(),
            onClick = { expanded = true },
        ) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        current?.label ?: "Select",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (current != null) {
                        Text(
                            Format.money(current.balance, current.currency),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        )
                    }
                }
                Text("▾", color = MaterialTheme.colorScheme.primary)
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            if (allowNone) {
                DropdownMenuItem(
                    text = { Text("—") },
                    onClick = { onSelect(""); expanded = false }
                )
            }
            accounts.forEach { acc ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(acc.label, fontWeight = FontWeight.SemiBold)
                            Text(
                                acc.accountNumber,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            )
                        }
                    },
                    onClick = { onSelect(acc.accountNumber); expanded = false },
                )
            }
        }
    }
}