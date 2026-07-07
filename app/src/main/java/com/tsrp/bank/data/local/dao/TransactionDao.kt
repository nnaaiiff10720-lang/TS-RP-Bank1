package com.tsrp.bank.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tsrp.bank.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tx: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<TransactionEntity>)

    @Query("SELECT * FROM transactions WHERE ownerUsername = :username ORDER BY timestamp DESC")
    fun observeForUser(username: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE ownerUsername = :username AND accountNumber = :accountNumber ORDER BY timestamp DESC")
    fun observeForAccount(username: String, accountNumber: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE ownerUsername = :username ORDER BY timestamp DESC LIMIT :limit")
    suspend fun recent(username: String, limit: Int): List<TransactionEntity>
}