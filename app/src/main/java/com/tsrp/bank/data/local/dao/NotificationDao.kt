package com.tsrp.bank.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tsrp.bank.data.local.entity.NotificationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<NotificationEntity>)

    @Query("SELECT * FROM notifications WHERE ownerUsername = :username ORDER BY timestamp DESC")
    fun observeForUser(username: String): Flow<List<NotificationEntity>>

    @Query("UPDATE notifications SET read = 1 WHERE ownerUsername = :username")
    suspend fun markAllRead(username: String)

    @Query("UPDATE notifications SET read = 1 WHERE id = :id")
    suspend fun markRead(id: Long)

    @Query("DELETE FROM notifications WHERE id = :id")
    suspend fun deleteById(id: Long)
}