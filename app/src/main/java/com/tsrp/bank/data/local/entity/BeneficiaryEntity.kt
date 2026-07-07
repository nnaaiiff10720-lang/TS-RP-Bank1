package com.tsrp.bank.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "beneficiaries")
data class BeneficiaryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerUsername: String,
    val name: String,
    val accountNumber: String,
    val bankName: String,
    val nickname: String? = null,
)