package com.chatway.data.sync

import androidx.work.WorkManager
import com.chatway.data.local.dao.SyncQueueDao
import com.chatway.data.local.entities.SyncQueueEntity
import com.chatway.data.model.Message
import com.chatway.utils.NetworkMonitor
import com.chatway.workers.MessageSyncWorker
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncManager @Inject constructor(
    private val syncQueueDao: SyncQueueDao,
    private val workManager: WorkManager,
    private val networkMonitor: NetworkMonitor,
    private val gson: Gson
) {
    
    private val scope = CoroutineScope(Dispatchers.IO)
    
    init {
        observeNetworkChanges()
    }
    
    private fun observeNetworkChanges() {
        scope.launch {
            networkMonitor.isConnected.collectLatest { isConnected ->
                if (isConnected) {
                    triggerSync()
                }
            }
        }
    }
    
    suspend fun queueMessageForSync(message: Message) {
        val syncItem = SyncQueueEntity(
            id = UUID.randomUUID().toString(),
            type = "MESSAGE",
            action = "CREATE",
            data = gson.toJson(message),
            timestamp = System.currentTimeMillis()
        )
        syncQueueDao.insertSyncItem(syncItem)
        triggerSync()
    }
    
    suspend fun queueMessageUpdate(messageId: String, updates: Map<String, Any>) {
        val syncItem = SyncQueueEntity(
            id = UUID.randomUUID().toString(),
            type = "MESSAGE",
            action = "UPDATE",
            data = gson.toJson(mapOf("id" to messageId, "updates" to updates)),
            timestamp = System.currentTimeMillis()
        )
        syncQueueDao.insertSyncItem(syncItem)
        triggerSync()
    }
    
    suspend fun queueUserStatusUpdate(userId: String, isOnline: Boolean) {
        val syncItem = SyncQueueEntity(
            id = UUID.randomUUID().toString(),
            type = "USER_STATUS",
            action = "UPDATE",
            data = gson.toJson(mapOf("userId" to userId, "isOnline" to isOnline)),
            timestamp = System.currentTimeMillis()
        )
        syncQueueDao.insertSyncItem(syncItem)
        triggerSync()
    }
    
    private fun triggerSync() {
        MessageSyncWorker.enqueueSync(workManager)
    }
    
    suspend fun getPendingCount(): Int {
        return syncQueueDao.getAllPendingSync().size
    }
    
    suspend fun clearFailedItems() {
        syncQueueDao.deleteFailedItems()
    }
}