package com.chatway.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatway.domain.model.Contact
import com.chatway.data.model.Group
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

data class GroupCreationUiState(
    val contacts: List<Contact> = emptyList(),
    val selectedContacts: List<Contact> = emptyList(),
    val groupName: String = "",
    val groupPhoto: Uri? = null,
    val isCreating: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)

class GroupCreationViewModel(
    private val groupRepository: com.chatway.data.repository.GroupRepository = com.chatway.data.repository.GroupRepository(
        FirebaseFirestore.getInstance(),
        FirebaseAuth.getInstance()
    ),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val storage: FirebaseStorage = FirebaseStorage.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    private val _uiState = MutableStateFlow(GroupCreationUiState())
    val uiState: StateFlow<GroupCreationUiState> = _uiState.asStateFlow()

    init {
        loadContacts()
    }

    private fun loadContacts() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                // Load contacts from Firestore or local database
                val contacts = groupRepository.getContacts()
                _uiState.value = _uiState.value.copy(
                    contacts = contacts,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message,
                    isLoading = false
                )
            }
        }
    }

    fun addContact(contact: Contact) {
        val currentSelected = _uiState.value.selectedContacts.toMutableList()
        if (!currentSelected.contains(contact)) {
            currentSelected.add(contact)
            _uiState.value = _uiState.value.copy(selectedContacts = currentSelected)
        }
    }

    fun removeContact(contact: Contact) {
        val currentSelected = _uiState.value.selectedContacts.toMutableList()
        currentSelected.remove(contact)
        _uiState.value = _uiState.value.copy(selectedContacts = currentSelected)
    }

    fun setGroupName(name: String) {
        if (name.length <= 25) {
            _uiState.value = _uiState.value.copy(groupName = name)
        }
    }

    fun setGroupPhoto(uri: Uri?) {
        _uiState.value = _uiState.value.copy(groupPhoto = uri)
    }

    fun createGroup() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isCreating = true)
            
            try {
                val currentUser = auth.currentUser
                requireNotNull(currentUser) { "User not authenticated" }
                
                val groupId = UUID.randomUUID().toString()
                val groupPhotoUrl = uploadGroupPhoto(groupId)
                
                // Create group document
                val group = Group(
                    id = groupId,
                    name = _uiState.value.groupName,
                    description = "",
                    photoUrl = groupPhotoUrl,
                    createdBy = currentUser.uid,
                    createdAt = System.currentTimeMillis(),
                    members = (_uiState.value.selectedContacts.map { it.id } + currentUser.uid).distinct(),
                    admins = listOf(currentUser.uid),
                    isActive = true
                )
                
                // Save group to Firestore
                saveGroupToFirestore(group)
                
                // Add group to each member's groups collection
                addGroupToMembers(group)
                
                // Send welcome message
                sendWelcomeMessage(groupId)
                
                _uiState.value = _uiState.value.copy(isCreating = false)
                
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isCreating = false,
                    error = e.message
                )
            }
        }
    }

    private suspend fun uploadGroupPhoto(groupId: String): String? {
        val photoUri = _uiState.value.groupPhoto ?: return null
        
        try {
            val storageRef = storage.reference
                .child("groups")
                .child(groupId)
                .child("photo.jpg")
                
            val uploadTask = storageRef.putFile(photoUri).await()
            return storageRef.downloadUrl.await().toString()
        } catch (e: Exception) {
            // Log error but don't fail group creation
            return null
        }
    }

    private suspend fun saveGroupToFirestore(group: Group) {
        firestore.collection("groups")
            .document(group.id)
            .set(group)
            .await()
    }

    private suspend fun addGroupToMembers(group: Group) {
        val batch = firestore.batch()
        
        group.members.forEach { memberId ->
            val memberGroupRef = firestore
                .collection("users")
                .document(memberId)
                .collection("groups")
                .document(group.id)
                
            batch.set(memberGroupRef, mapOf(
                "groupId" to group.id,
                "joinedAt" to System.currentTimeMillis(),
                "role" to if (group.admins.contains(memberId)) "admin" else "member"
            ))
        }
        
        batch.commit().await()
    }

    private suspend fun sendWelcomeMessage(groupId: String) {
        val currentUser = auth.currentUser ?: return
        
        val welcomeMessage = mapOf(
            "id" to UUID.randomUUID().toString(),
            "senderId" to currentUser.uid,
            "senderName" to (currentUser.displayName ?: "User"),
            "message" to "Welcome to the group! 🎉",
            "type" to "system",
            "timestamp" to System.currentTimeMillis(),
            "isEdited" to false,
            "reactions" to emptyMap<String, List<String>>()
        )
        
        firestore.collection("groups")
            .document(groupId)
            .collection("messages")
            .document(welcomeMessage["id"] as String)
            .set(welcomeMessage)
            .await()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun resetState() {
        _uiState.value = GroupCreationUiState()
        loadContacts()
    }
}

// Repository class for data operations
class GroupRepository {
    private val firestore = FirebaseFirestore.getInstance()
    
    suspend fun getContacts(): List<Contact> {
        // This would typically fetch from your contacts collection
        // For now, returning mock data
        return listOf(
            Contact(
                id = "user1",
                name = "GORDX",
                phone = "+1234567890",
                status = "Available",
                isOnline = true,
                lastSeen = System.currentTimeMillis(),
                photoUrl = null
            ),
            Contact(
                id = "user2", 
                name = "Anuj",
                phone = "+1234567891",
                status = "Busy",
                isOnline = false,
                lastSeen = System.currentTimeMillis() - 3600000, // 1 hour ago
                photoUrl = null
            ),
            Contact(
                id = "user3",
                name = "Rashbihari",
                phone = "+1234567892", 
                status = "Available",
                isOnline = false,
                lastSeen = System.currentTimeMillis() - 86400000, // 1 day ago
                photoUrl = null
            ),
            Contact(
                id = "user4",
                name = "Shivam",
                phone = "+1234567893",
                status = "In a meeting",
                isOnline = true,
                lastSeen = System.currentTimeMillis(),
                photoUrl = null
            ),
            Contact(
                id = "user5",
                name = "Gurmeet", 
                phone = "+1234567894",
                status = "Available",
                isOnline = false,
                lastSeen = System.currentTimeMillis() - 1800000, // 30 min ago
                photoUrl = null
            ),
            Contact(
                id = "user6",
                name = "Anin",
                phone = "+1234567895",
                status = "Coding...",
                isOnline = true,
                lastSeen = System.currentTimeMillis(),
                photoUrl = null
            )
        )
    }
}