package com.tsrp.bank.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tsrp.bank.data.local.entity.BeneficiaryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BeneficiaryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(b: BeneficiaryEntity): Long

    @Delete
    suspend fun delete(b: BeneficiaryEntity)

    @Query("SELECT * FROM beneficiaries WHERE ownerUsername = :username ORDER BY name ASC")
    fun observeForUser(username: String): Flow<List<BeneficiaryEntity>>

    @Query("SELECT * FROM beneficiaries WHERE ownerUsername = :username")
    suspend fun listForUser(username: String): List<BeneficiaryEntity>
}