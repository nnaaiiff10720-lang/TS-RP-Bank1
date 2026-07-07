package com.tsrp.bank.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val username: String,
    val password: String,
)

@Serializable
data class LoginResponse(
    val token: String,
    val refreshToken: String? = null,
    val fullName: String,
    val accountNumber: String,
)

@Serializable
data class AccountDto(
    val accountNumber: String,
    val type: String,
    val label: String,
    val balance: Double,
    val currency: String,
    val iban: String,
)

@Serializable
data class TransferRequest(
    val fromAccount: String,
    val toAccount: String,
    val amount: Double,
    val note: String? = null,
    @SerialName("save_beneficiary") val saveBeneficiary: Boolean = false,
)

@Serializable
data class TransferResponse(
    val transactionId: Long,
    val status: String,
    val timestamp: Long,
)

@Serializable
data class TransactionDto(
    val id: Long,
    val accountNumber: String,
    val title: String,
    val category: String,
    val type: String,
    val amount: Double,
    val currency: String,
    val timestamp: Long,
    val counterparty: String? = null,
    val note: String? = null,
)

@Serializable
data class GenericResponse(
    val success: Boolean,
    val message: String? = null,
)