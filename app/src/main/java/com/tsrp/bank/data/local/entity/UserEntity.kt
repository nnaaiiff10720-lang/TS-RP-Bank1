package com.tsrp.bank.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val username: String,
    /** Stored as a salted-hash. Never plain text. */
    val passwordHash: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val accountNumber: String,
    val avatarUri: String? = null,
)