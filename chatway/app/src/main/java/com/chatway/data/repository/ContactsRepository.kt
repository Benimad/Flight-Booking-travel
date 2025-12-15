package com.chatway.data.repository

import android.Manifest
import android.content.ContentResolver
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract
import androidx.core.content.ContextCompat
import com.chatway.data.model.UserProfile
import com.chatway.data.network.FirebaseService
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Contact data class for device contacts
 */
data class DeviceContact(
    val id: String,
    val name: String,
    val phoneNumber: String,
    val normalizedPhone: String, // E.164 format
    val photoUri: String? = null
)

/**
 * Matched contact with ChatWay user
 */
data class MatchedContact(
    val contact: DeviceContact,
    val user: UserProfile,
    val isOnChatWay: Boolean = true
)

/**
 * Repository for syncing device contacts with Firebase
 * Implements WhatsApp-style contact discovery
 */
@Singleton
class ContactsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firestore: FirebaseFirestore,
    private val firebaseService: FirebaseService
) {

    companion object {
        private const val USERS_COLLECTION = "users"
        private const val CONTACTS_COLLECTION = "contacts"
    }

    private val _syncedContacts = MutableStateFlow<List<MatchedContact>>(emptyList())
    val syncedContacts: Flow<List<MatchedContact>> = _syncedContacts.asStateFlow()

    private val _deviceContacts = MutableStateFlow<List<DeviceContact>>(emptyList())
    val deviceContacts: Flow<List<DeviceContact>> = _deviceContacts.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: Flow<Boolean> = _isLoading.asStateFlow()

    // ═══════════════════════════════════════════════════════════════════════
    // 📱 DEVICE CONTACTS OPERATIONS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Check if contacts permission is granted
     */
    fun hasContactsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Read contacts from device
     */
    suspend fun fetchDeviceContacts(): Result<List<DeviceContact>> = withContext(Dispatchers.IO) {
        if (!hasContactsPermission()) {
            return@withContext Result.failure(Exception("Contacts permission not granted"))
        }

        try {
            val contacts = mutableListOf<DeviceContact>()
            val contentResolver: ContentResolver = context.contentResolver

            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.PHOTO_URI
            )

            val cursor = contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
            )

            cursor?.use {
                val idIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
                val nameIndex =
                    it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val numberIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val photoIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.PHOTO_URI)

                while (it.moveToNext()) {
                    val id = it.getString(idIndex) ?: continue
                    val name = it.getString(nameIndex) ?: "Unknown"
                    val number = it.getString(numberIndex) ?: continue
                    val photoUri = if (photoIndex >= 0) it.getString(photoIndex) else null

                    val normalizedNumber = normalizePhoneNumber(number)

                    // Avoid duplicates
                    if (contacts.none { c -> c.normalizedPhone == normalizedNumber }) {
                        contacts.add(
                            DeviceContact(
                                id = id,
                                name = name,
                                phoneNumber = number,
                                normalizedPhone = normalizedNumber,
                                photoUri = photoUri
                            )
                        )
                    }
                }
            }

            _deviceContacts.value = contacts
            Result.success(contacts)
        } catch (e: Exception) {
            Result.failure(Exception("Failed to read contacts: ${e.message}"))
        }
    }

    /**
     * Normalize phone number to E.164 format
     */
    private fun normalizePhoneNumber(phone: String): String {
        // Remove all non-digit characters except +
        val cleaned = phone.replace(Regex("[^+0-9]"), "")

        // If starts with 00, replace with +
        val normalized = if (cleaned.startsWith("00")) {
            "+" + cleaned.substring(2)
        } else if (!cleaned.startsWith("+")) {
            // Add default country code (you might want to get this dynamically)
            // For now, we'll just use the cleaned number
            cleaned
        } else {
            cleaned
        }

        return normalized
    }

    /**
     * Hash phone number for privacy
     */
    private fun hashPhoneNumber(phone: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(phone.toByteArray())
        return hashBytes.fold("") { str, it -> str + "%02x".format(it) }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 🔍 FIREBASE CONTACT SYNC
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Sync device contacts with Firebase to find ChatWay users
     * This is similar to WhatsApp's contact sync feature
     */
    suspend fun syncContactsWithFirebase(currentUserId: String): Result<List<MatchedContact>> {
        _isLoading.value = true

        return try {
            // First, fetch device contacts
            val contactsResult = fetchDeviceContacts()
            if (contactsResult.isFailure) {
                _isLoading.value = false
                return Result.failure(contactsResult.exceptionOrNull()!!)
            }

            val deviceContacts = contactsResult.getOrNull() ?: emptyList()

            if (deviceContacts.isEmpty()) {
                _isLoading.value = false
                return Result.success(emptyList())
            }

            // Get all phone numbers
            val phoneNumbers = deviceContacts.map { it.normalizedPhone }

            // Query Firebase for matching users
            val matchedUsers = findUsersWithPhoneNumbers(phoneNumbers, currentUserId)

            // Create matched contacts list
            val matchedContacts = mutableListOf<MatchedContact>()

            matchedUsers.forEach { user ->
                val deviceContact = deviceContacts.find {
                    it.normalizedPhone == user.phoneNumber ||
                            normalizePhoneNumber(user.phoneNumber ?: "") == it.normalizedPhone
                }

                if (deviceContact != null) {
                    matchedContacts.add(
                        MatchedContact(
                            contact = deviceContact,
                            user = user,
                            isOnChatWay = true
                        )
                    )
                }
            }

            _syncedContacts.value = matchedContacts
            _isLoading.value = false

            // Save synced contacts to Firestore for caching
            saveContactsToFirestore(currentUserId, matchedContacts)

            Result.success(matchedContacts)
        } catch (e: Exception) {
            _isLoading.value = false
            Result.failure(Exception("Contact sync failed: ${e.message}"))
        }
    }

    /**
     * Find users with matching phone numbers
     */
    private suspend fun findUsersWithPhoneNumbers(
        phoneNumbers: List<String>,
        currentUserId: String
    ): List<UserProfile> {
        val matchedUsers = mutableListOf<UserProfile>()

        // Firestore has a limit of 30 items per whereIn query
        phoneNumbers.chunked(30).forEach { chunk ->
            try {
                val queryResult = firestore.collection(USERS_COLLECTION)
                    .whereIn("phone", chunk)
                    .get()
                    .await()

                queryResult.documents.forEach { doc ->
                    // Exclude current user
                    if (doc.id != currentUserId) {
                        doc.toObject(UserProfile::class.java)?.let { user ->
                            matchedUsers.add(user.copy(id = doc.id))
                        }
                    }
                }
            } catch (e: Exception) {
                // Continue with next chunk if this one fails
            }
        }

        // Also try with phoneNumber field (backward compatibility)
        phoneNumbers.chunked(30).forEach { chunk ->
            try {
                val queryResult = firestore.collection(USERS_COLLECTION)
                    .whereIn("phoneNumber", chunk)
                    .get()
                    .await()

                queryResult.documents.forEach { doc ->
                    if (doc.id != currentUserId) {
                        doc.toObject(UserProfile::class.java)?.let { user ->
                            // Avoid duplicates
                            if (matchedUsers.none { it.id == doc.id }) {
                                matchedUsers.add(user.copy(id = doc.id))
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                // Continue with next chunk if this one fails
            }
        }

        return matchedUsers
    }

    /**
     * Save synced contacts to Firestore for caching
     */
    private suspend fun saveContactsToFirestore(
        userId: String,
        contacts: List<MatchedContact>
    ) {
        try {
            val contactsData = contacts.map { matched ->
                mapOf(
                    "userId" to matched.user.id,
                    "name" to matched.contact.name,
                    "phoneNumber" to matched.contact.normalizedPhone,
                    "deviceContactId" to matched.contact.id,
                    "lastSynced" to System.currentTimeMillis()
                )
            }

            // Use batch write for efficiency
            val batch = firestore.batch()
            val userContactsRef = firestore.collection(USERS_COLLECTION)
                .document(userId)
                .collection(CONTACTS_COLLECTION)

            // Clear existing contacts first
            val existingContacts = userContactsRef.get().await()
            existingContacts.documents.forEach { doc ->
                batch.delete(doc.reference)
            }

            // Add new contacts
            contactsData.forEach { contact ->
                val docRef = userContactsRef.document(contact["userId"] as String)
                batch.set(docRef, contact)
            }

            batch.commit().await()
        } catch (e: Exception) {
            // Log error but don't fail - caching is not critical
        }
    }

    /**
     * Get cached contacts from Firestore
     */
    suspend fun getCachedContacts(userId: String): Result<List<MatchedContact>> {
        return try {
            val cachedDocs = firestore.collection(USERS_COLLECTION)
                .document(userId)
                .collection(CONTACTS_COLLECTION)
                .get()
                .await()

            val matchedContacts = mutableListOf<MatchedContact>()

            cachedDocs.documents.forEach { doc ->
                val contactUserId = doc.getString("userId") ?: return@forEach

                // Get the user profile
                val userDoc = firestore.collection(USERS_COLLECTION)
                    .document(contactUserId)
                    .get()
                    .await()

                userDoc.toObject(UserProfile::class.java)?.let { user ->
                    matchedContacts.add(
                        MatchedContact(
                            contact = DeviceContact(
                                id = doc.getString("deviceContactId") ?: "",
                                name = doc.getString("name") ?: user.name ?: "",
                                phoneNumber = doc.getString("phoneNumber") ?: "",
                                normalizedPhone = doc.getString("phoneNumber") ?: ""
                            ),
                            user = user.copy(id = userDoc.id),
                            isOnChatWay = true
                        )
                    )
                }
            }

            _syncedContacts.value = matchedContacts
            Result.success(matchedContacts)
        } catch (e: Exception) {
            Result.failure(Exception("Failed to get cached contacts: ${e.message}"))
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 📤 INVITE CONTACTS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Get contacts not on ChatWay (for invite feature)
     */
    suspend fun getContactsNotOnChatWay(): Result<List<DeviceContact>> {
        return try {
            val allContacts = _deviceContacts.value
            val matchedPhones = _syncedContacts.value.map { it.contact.normalizedPhone }

            val notOnChatWay = allContacts.filter { contact ->
                contact.normalizedPhone !in matchedPhones
            }

            Result.success(notOnChatWay)
        } catch (e: Exception) {
            Result.failure(Exception("Failed to get contacts not on ChatWay: ${e.message}"))
        }
    }

    /**
     * Search contacts (both device and ChatWay)
     */
    fun searchContacts(query: String): List<MatchedContact> {
        val lowercaseQuery = query.lowercase()
        return _syncedContacts.value.filter { matched ->
            matched.contact.name.lowercase().contains(lowercaseQuery) ||
                    matched.contact.phoneNumber.contains(query) ||
                    matched.user.name?.lowercase()?.contains(lowercaseQuery) == true
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 🔄 REFRESH OPERATIONS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Force refresh contacts sync
     */
    suspend fun refreshContacts(currentUserId: String): Result<List<MatchedContact>> {
        return syncContactsWithFirebase(currentUserId)
    }

    /**
     * Clear cached contacts
     */
    fun clearCache() {
        _syncedContacts.value = emptyList()
        _deviceContacts.value = emptyList()
    }
}
