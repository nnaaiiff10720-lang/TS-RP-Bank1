package com.tsrp.bank.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.tsrp.bank.data.local.dao.AccountDao
import com.tsrp.bank.data.local.dao.BeneficiaryDao
import com.tsrp.bank.data.local.dao.CardDao
import com.tsrp.bank.data.local.dao.NotificationDao
import com.tsrp.bank.data.local.dao.TransactionDao
import com.tsrp.bank.data.local.dao.UserDao
import com.tsrp.bank.data.local.entity.AccountEntity
import com.tsrp.bank.data.local.entity.BeneficiaryEntity
import com.tsrp.bank.data.local.entity.CardEntity
import com.tsrp.bank.data.local.entity.NotificationEntity
import com.tsrp.bank.data.local.entity.TransactionEntity
import com.tsrp.bank.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        AccountEntity::class,
        CardEntity::class,
        TransactionEntity::class,
        BeneficiaryEntity::class,
        NotificationEntity::class,
    ],
    version = 1,
    exportSchema = false
)
abstract class TSRPDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun accountDao(): AccountDao
    abstract fun cardDao(): CardDao
    abstract fun transactionDao(): TransactionDao
    abstract fun beneficiaryDao(): BeneficiaryDao
    abstract fun notificationDao(): NotificationDao

    companion object { const val NAME = "tsrp_bank.db" }
}