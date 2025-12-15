package com.chatway.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class Location(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val altitude: Double = 0.0
)

data class NearbyFriend(
    val id: String = "",
    val name: String = "",
    val location: Location = Location(),
    val distance: Float = 0f,
    val bearing: Float = 0f,
    val isOnline: Boolean = false,
    val isMoving: Boolean = false,
    val lastSeen: String = "Just now",
    val avatarUrl: String? = null
)

data class ARLocationUiState(
    val nearbyFriends: List<NearbyFriend> = emptyList(),
    val currentLocation: Location = Location(),
    val compassDirection: Float = 0f,
    val selectedFriend: NearbyFriend? = null,
    val isSharingLocation: Boolean = false,
    val isARMode: Boolean = true,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ARLocationViewModel @Inject constructor() : ViewModel() {
    
    private val _uiState = MutableStateFlow(ARLocationUiState())
    val uiState: StateFlow<ARLocationUiState> = _uiState.asStateFlow()
    
    fun startLocationTracking() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            kotlinx.coroutines.delay(1000)
            _uiState.value = _uiState.value.copy(
                currentLocation = Location(
                    latitude = 40.7128,
                    longitude = -74.0060,
                    altitude = 10.0
                ),
                isLoading = false
            )
        }
    }
    
    fun loadNearbyFriends() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            kotlinx.coroutines.delay(1000)
            
            val sampleFriends = listOf(
                NearbyFriend(
                    id = "1",
                    name = "John",
                    location = Location(40.7138, -74.0070, 10.0),
                    distance = 250f,
                    lastSeen = "2 mins ago"
                ),
                NearbyFriend(
                    id = "2",
                    name = "Jane",
                    location = Location(40.7118, -74.0050, 10.0),
                    distance = 500f,
                    lastSeen = "5 mins ago"
                )
            )
            
            _uiState.value = _uiState.value.copy(
                nearbyFriends = sampleFriends,
                isLoading = false
            )
        }
    }
    
    fun selectFriend(friend: NearbyFriend) {
        _uiState.value = _uiState.value.copy(selectedFriend = friend)
    }
    
    fun toggleARMode() {
        _uiState.value = _uiState.value.copy(
            isARMode = !_uiState.value.isARMode
        )
    }
    
    fun toggleLocationSharing() {
        _uiState.value = _uiState.value.copy(
            isSharingLocation = !_uiState.value.isSharingLocation
        )
    }
    
    fun navigateToFriend(friend: NearbyFriend) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(selectedFriend = friend)
        }
    }
    
    fun sendLocationMessage(friend: NearbyFriend) {
        viewModelScope.launch {
            
        }
    }
}
