package com.tsrp.bank.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tsrp.bank.data.local.entity.CardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CardDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(cards: List<CardEntity>)

    @Query("SELECT * FROM cards WHERE ownerUsername = :username")
    fun observeForUser(username: String): Flow<List<CardEntity>>

    @Query("SELECT * FROM cards WHERE ownerUsername = :username")
    suspend fun listForUser(username: String): List<CardEntity>

    @Query("UPDATE cards SET isFrozen = :frozen WHERE cardId = :cardId")
    suspend fun setFrozen(cardId: String, frozen: Boolean)
}