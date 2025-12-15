package com.chatway.data.local.dao

import androidx.room.*
import com.chatway.data.local.entities.SyncQueueEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SyncQueueDao {
    
    @Query("SELECT * FROM sync_queue ORDER BY timestamp ASC")
    suspend fun getAllPendingSync(): List<SyncQueueEntity>
    
    @Query("SELECT * FROM sync_queue WHERE retryCount < maxRetries ORDER BY timestamp ASC")
    suspend fun getPendingSyncItems(): List<SyncQueueEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyncItem(item: SyncQueueEntity)
    
    @Update
    suspend fun updateSyncItem(item: SyncQueueEntity)
    
    @Delete
    suspend fun deleteSyncItem(item: SyncQueueEntity)
    
    @Query("DELETE FROM sync_queue WHERE id = :id")
    suspend fun deleteSyncItemById(id: String)
    
    @Query("DELETE FROM sync_queue WHERE retryCount >= maxRetries")
    suspend fun deleteFailedItems()
    
    @Query("SELECT COUNT(*) FROM sync_queue WHERE retryCount < maxRetries")
    fun getPendingCount(): Flow<Int>
}