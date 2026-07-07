package com.tsrp.bank.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AccountType { CURRENT, SAVINGS }

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey val accountNumber: String,
    val ownerUsername: String,
    val type: AccountType,
    val label: String,
    val balance: Double,
    val currency: String = "USD",
    val iban: String,
)