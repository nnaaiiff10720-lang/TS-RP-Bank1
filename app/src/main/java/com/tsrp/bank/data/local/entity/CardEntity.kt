package com.tsrp.bank.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cards")
data class CardEntity(
    @PrimaryKey val cardId: String,
    val ownerUsername: String,
    val holderName: String,
    val brand: String,           // VISA / MASTERCARD / etc.
    val maskedNumber: String,    // **** **** **** 1234
    val expiry: String,          // MM/YY
    val cvv: String,             // stored encrypted at app layer
    val isFrozen: Boolean = false,
    val isVirtual: Boolean = false,
    val colorHex: Long = 0xFF19376D,
)