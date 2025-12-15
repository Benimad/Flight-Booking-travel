package com.chatway.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "secret_folders")
data class SecretFolder(
    @PrimaryKey val id: String,
    val name: String,
    val isEnabled: Boolean = false,
    val passcode: String, // Hash du code
    val isHidden: Boolean = false, // Mode incognito
    val createdAt: Long = System.currentTimeMillis(),
    val lastAccessedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "secret_conversations")
data class SecretConversation(
    @PrimaryKey val id: String,
    val folderId: String,
    val participantId: String,
    val isArchived: Boolean = false,
    val lastMessageAt: Long = 0L,
    val encryptionKey: String // Clé de chiffrement spécifique
)

data class SecretFolderSettings(
    val autoLockTimeout: Long = 300000L, // 5 minutes
    val requireBiometric: Boolean = false,
    val hideFromRecents: Boolean = true,
    val fakePasscode: String? = null, // Code qui ouvre un faux dossier
    val decoyMode: Boolean = false
)

enum class SecretFolderAccess {
    LOCKED,
    UNLOCKED,
    DECOY_MODE,
    BIOMETRIC_REQUIRED
}