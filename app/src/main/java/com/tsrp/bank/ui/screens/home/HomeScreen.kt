package com.tsrp.bank.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Login
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tsrp.bank.R
import com.tsrp.bank.data.local.entity.TransactionEntity
import com.tsrp.bank.data.local.entity.TransactionType
import com.tsrp.bank.ui.components.Avatar
import com.tsrp.bank.ui.components.BankCardView
import com.tsrp.bank.ui.components.CardSurface
import com.tsrp.bank.ui.components.QuickAction
import com.tsrp.bank.ui.components.SectionHeader
import com.tsrp.bank.utils.Format
import com.tsrp.bank.utils.Greeting
import com.tsrp.bank.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    onTransfer: () -> Unit,
    onStatement: (String) -> Unit,
    onQrPay: () -> Unit,
    onBeneficiaries: () -> Unit,
    onNotifications: () -> Unit,
    vm: HomeViewModel = hiltViewModel(),
) {
    val state by vm.state.collectAsState()

    val firstName = state.user?.fullName?.split(" ")?.firstOrNull().orEmpty()
    val partOfDay = Greeting.partOfDay()

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top brand header
        Box(
            Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF07172E),
                            Color(0xFF0B2447),
                            Color(0xFF19376D),
                        )
                    )
                )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp),
        ) {
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(name = firstName.ifBlank { "TS" }, size = 44.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                stringResource(R.string.home_greeting, stringResource(stringResForGreeting(partOfDay))),
                                color = Color.White.copy(alpha = 0.85f),
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text(
                                firstName.ifBlank { stringResource(R.string.app_name) },
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    Row {
                        IconButton(onClick = onNotifications) {
                            Icon(Icons.Outlined.Notifications, contentDescription = "Alerts", tint = Color.White)
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(20.dp))
                CardSurface(
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth(),
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text(
                            stringResource(R.string.home_balance),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (state.hideBalance) "••••••" else Format.money(state.totalBalance, "USD"),
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.width(8.dp))
                            IconButton(onClick = { vm.toggleBalance() }) {
                                Icon(
                                    imageVector = if (state.hideBalance) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = stringResource(R.string.home_eye_toggle),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row {
                            state.accounts.take(2).forEach { acc ->
                                PillTag(
                                    text = acc.label,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    onColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                Spacer(Modifier.width(8.dp))
                            }
                        }
                    }
                }
            }

            // Quick actions
            item {
                Spacer(Modifier.height(18.dp))
                CardSurface(
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth(),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            stringResource(R.string.home_actions),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            QuickAction(
                                label = stringResource(R.string.home_quick_transfer),
                                icon = Icons.Outlined.Login,
                                onClick = onTransfer,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            QuickAction(
                                label = stringResource(R.string.home_quick_deposit),
                                icon = Icons.Outlined.Add,
                                onClick = onTransfer,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            QuickAction(
                                label = stringResource(R.string.home_quick_withdraw),
                                icon = Icons.Outlined.Remove,
                                onClick = onTransfer,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            QuickAction(
                                label = stringResource(R.string.home_quick_pay),
                                icon = Icons.Outlined.Receipt,
                                onClick = onTransfer,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            QuickAction(
                                label = stringResource(R.string.home_quick_qr),
                                icon = Icons.Outlined.QrCodeScanner,
                                onClick = onQrPay,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            QuickAction(
                                label = stringResource(R.string.home_quick_statement),
                                icon = Icons.Outlined.Description,
                                onClick = {
                                    state.accounts.firstOrNull()?.let { onStatement(it.accountNumber) }
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Cards carousel
            item {
                Spacer(Modifier.height(20.dp))
                SectionHeader(
                    title = stringResource(R.string.home_cards),
                    action = stringResource(R.string.home_view_all),
                    onAction = { state.cards.firstOrNull()?.let { onStatement(it.cardId) } }
                )
                if (state.cards.isEmpty()) {
                    Text(
                        text = "—",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                } else {
                    LazyRow(
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.cards, key = { it.cardId }) { card ->
                            BankCardView(
                                card = card,
                                modifier = Modifier.width(300.dp),
                            )
                        }
                    }
                }
            }

            // Recent transactions
            item {
                Spacer(Modifier.height(20.dp))
                SectionHeader(
                    title = stringResource(R.string.home_recent),
                    action = stringResource(R.string.home_view_all),
                    onAction = {
                        state.accounts.firstOrNull()?.let { onStatement(it.accountNumber) }
                    },
                )
            }
            if (state.transactions.isEmpty()) {
                item {
                    Text(
                        text = "—",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
            } else {
                items(state.transactions.take(5), key = { it.id }) { tx ->
                    TransactionRow(tx)
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
private fun PillTag(text: String, color: Color, onColor: Color) {
    Box(
        Modifier
            .clip(MaterialTheme.shapes.small)
            .background(color)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text, color = onColor, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun stringResForGreeting(part: String): Int = when (part) {
    "morning" -> com.tsrp.bank.R.string.greeting_morning
    "afternoon" -> com.tsrp.bank.R.string.greeting_afternoon
    "evening" -> com.tsrp.bank.R.string.greeting_evening
    else -> com.tsrp.bank.R.string.greeting_night
}

@Composable
private fun TransactionRow(tx: TransactionEntity) {
    val isCredit = tx.type == TransactionType.CREDIT
    val tint = if (isCredit) Color(0xFF2E7D32) else Color(0xFFC62828)
    CardSurface(
        modifier = Modifier
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .fillMaxWidth(),
    ) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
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
                    tint = tint,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(tx.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    Format.relativeTime(tx.timestamp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                )
            }
            Text(
                text = (if (isCredit) "+" else "−") + Format.money(tx.amount, tx.currency),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = tint,
            )
        }
    }
}