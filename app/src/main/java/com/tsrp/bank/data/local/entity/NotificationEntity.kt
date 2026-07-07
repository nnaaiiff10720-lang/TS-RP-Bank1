package com.tsrp.bank.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class NotificationType { TRANSFER, LOGIN, BILL, SECURITY, SYSTEM }

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerUsername: String,
    val title: String,
    val body: String,
    val type: NotificationType,
    val timestamp: Long,
    val read: Boolean = false,
)