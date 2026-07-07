package com.tsrp.bank.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionType { DEBIT, CREDIT }
enum class TransactionCategory { SALARY, GROCERY, TRANSFER_IN, TRANSFER_OUT, BILL_PAYMENT, OTHER }

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerUsername: String,
    val accountNumber: String,
    val title: String,
    val category: TransactionCategory,
    val type: TransactionType,
    val amount: Double,
    val currency: String = "USD",
    val timestamp: Long,
    val counterparty: String? = null,
    val note: String? = null,
)