package com.tsrp.bank.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tsrp.bank.data.local.entity.AccountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(account: AccountEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(accounts: List<AccountEntity>)

    @Update
    suspend fun update(account: AccountEntity)

    @Query("SELECT * FROM accounts WHERE ownerUsername = :username ORDER BY type ASC")
    fun observeForUser(username: String): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE ownerUsername = :username")
    suspend fun listForUser(username: String): List<AccountEntity>

    @Query("SELECT * FROM accounts WHERE accountNumber = :accountNumber LIMIT 1")
    suspend fun findByNumber(accountNumber: String): AccountEntity?

    @Query("UPDATE accounts SET balance = :balance WHERE accountNumber = :accountNumber")
    suspend fun updateBalance(accountNumber: String, balance: Double)
}