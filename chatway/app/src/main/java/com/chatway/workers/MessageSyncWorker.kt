package com.chatway.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.chatway.data.local.dao.SyncQueueDao
import com.chatway.data.remote.FirestoreDataSource
import com.chatway.utils.NetworkMonitor
import com.google.gson.Gson
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

@HiltWorker
class MessageSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val syncQueueDao: SyncQueueDao,
    private val firestoreDataSource: FirestoreDataSource,
    private val networkMonitor: NetworkMonitor,
    private val gson: Gson
) : CoroutineWorker(context, workerParams) {
    
    companion object {
        const val WORK_NAME = "message_sync_work"
        
        fun enqueueSync(workManager: WorkManager) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            
            val syncRequest = OneTimeWorkRequestBuilder<MessageSyncWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    15,
                    TimeUnit.SECONDS
                )
                .build()
            
            workManager.enqueueUniqueWork(
                WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                syncRequest
            )
        }
    }
    
    override suspend fun doWork(): Result {
        return try {
            if (!networkMonitor.isConnected.first()) {
                return Result.retry()
            }
            
            val pendingItems = syncQueueDao.getPendingSyncItems()
            var successCount = 0
            var failureCount = 0
            
            pendingItems.forEach { item ->
                try {
                    when (item.type) {
                        "MESSAGE" -> {
                            when (item.action) {
                                "CREATE" -> {
                                    val message = gson.fromJson(item.data, com.chatway.data.model.Message::class.java)
                                    val messageMap = mapOf(
                                        "id" to message.id,
                                        "conversationId" to message.conversationId,
                                        "senderId" to message.senderId,
                                        "senderName" to message.senderName,
                                        "senderPhotoUrl" to message.senderPhotoUrl,
                                        "text" to message.text,
                                        "imageUrl" to message.imageUrl,
                                        "audioUrl" to message.audioUrl,
                                        "videoUrl" to message.videoUrl,
                                        "documentUrl" to message.documentUrl,
                                        "type" to message.type.name,
                                        "timestamp" to message.timestamp,
                                        "status" to message.status.name,
                                        "replyToMessageId" to message.replyToMessageId,
                                        "replyToText" to message.replyToText,
                                        "isDeleted" to message.isDeleted
                                    )
                                    val result = firestoreDataSource.sendMessage(message.conversationId, messageMap)
                                    if (result.isSuccess) {
                                        syncQueueDao.deleteSyncItemById(item.id)
                                        successCount++
                                    } else {
                                        handleRetry(item)
                                        failureCount++
                                    }
                                }
                                "UPDATE" -> {
                                    // Handle message updates
                                    syncQueueDao.deleteSyncItemById(item.id)
                                    successCount++
                                }
                                "DELETE" -> {
                                    // Handle message deletions
                                    syncQueueDao.deleteSyncItemById(item.id)
                                    successCount++
                                }
                            }
                        }
                        "USER_STATUS" -> {
                            // Handle user status updates
                            syncQueueDao.deleteSyncItemById(item.id)
                            successCount++
                        }
                    }
                } catch (e: Exception) {
                    handleRetry(item)
                    failureCount++
                }
            }
            
            // Clean up failed items that exceeded max retries
            syncQueueDao.deleteFailedItems()

            return if (failureCount == 0) Result.success() else Result.retry()

        } catch (e: Exception) {
            return Result.retry()
        }
    }
    
    private suspend fun handleRetry(item: com.chatway.data.local.entities.SyncQueueEntity) {
        val updatedItem = item.copy(retryCount = item.retryCount + 1)
        if (updatedItem.retryCount < updatedItem.maxRetries) {
            syncQueueDao.updateSyncItem(updatedItem)
        } else {
            syncQueueDao.deleteSyncItemById(updatedItem.id)
        }
    }
}