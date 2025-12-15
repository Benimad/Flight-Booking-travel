package com.chatway.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatway.webrtc.FirestoreSignalingClient
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.webrtc.SurfaceViewRenderer

data class CallUiState(
    val isConnected: Boolean = false,
    val isMuted: Boolean = false,
    val isCameraEnabled: Boolean = true,
    val isVideoEnabled: Boolean = true,
    val isSpeakerEnabled: Boolean = false,
    val callDuration: Long = 0L,
    val connectionQuality: String = "good", // good, fair, poor
    val error: String? = null
)

class CallViewModel(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CallUiState())
    val uiState: StateFlow<CallUiState> = _uiState.asStateFlow()
    
    private var signalingClient: FirestoreSignalingClient? = null
    
    init {
        initializeSignalingClient()
    }
    
    private fun initializeSignalingClient() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            signalingClient = FirestoreSignalingClient(currentUserId = currentUser.uid)
            listenForIncomingCalls()
        }
    }
    
    private fun listenForIncomingCalls() {
        viewModelScope.launch {
            signalingClient?.startListeningForIncomingCalls()
        }
    }
    
    fun toggleMute() {
        val newMutedState = !_uiState.value.isMuted
        _uiState.value = _uiState.value.copy(isMuted = newMutedState)
        // TODO: Implement actual mute/unmute logic with WebRTC
    }
    
    fun toggleCamera() {
        val newCameraState = !_uiState.value.isCameraEnabled
        _uiState.value = _uiState.value.copy(isCameraEnabled = newCameraState)
        // TODO: Implement actual camera toggle logic with WebRTC
    }
    
    fun toggleVideo() {
        val newVideoState = !_uiState.value.isVideoEnabled
        _uiState.value = _uiState.value.copy(isVideoEnabled = newVideoState)
        // TODO: Implement actual video toggle logic with WebRTC
    }
    
    fun toggleSpeaker() {
        val newSpeakerState = !_uiState.value.isSpeakerEnabled
        _uiState.value = _uiState.value.copy(isSpeakerEnabled = newSpeakerState)
        // TODO: Implement actual speaker toggle logic
    }
    
    fun switchCamera() {
        // TODO: Implement camera switching logic
    }
    
    fun startCall(targetUserId: String, isVideo: Boolean) {
        viewModelScope.launch {
            try {
                val callId = signalingClient?.initiateCall(targetUserId, isVideo)
                if (callId != null) {
                    signalingClient?.startListeningForCall(callId)
                    _uiState.value = _uiState.value.copy(
                        isVideoEnabled = isVideo,
                        isConnected = true
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
    
    fun acceptCall(callId: String) {
        viewModelScope.launch {
            try {
                signalingClient?.acceptCall(callId)
                signalingClient?.startListeningForCall(callId)
                _uiState.value = _uiState.value.copy(isConnected = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
    
    fun rejectCall(callId: String) {
        viewModelScope.launch {
            try {
                signalingClient?.rejectCall(callId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
    
    fun endCall(callId: String, targetUserId: String) {
        viewModelScope.launch {
            try {
                signalingClient?.endCall(callId, targetUserId)
                _uiState.value = _uiState.value.copy(isConnected = false)
                resetCallState()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
    
    fun bindLocalVideoView(view: SurfaceViewRenderer) {
        // TODO: Bind local video stream to the SurfaceViewRenderer
        // This would be implemented with WebRTC PeerConnection
    }
    
    fun bindRemoteVideoView(view: SurfaceViewRenderer) {
        // TODO: Bind remote video stream to the SurfaceViewRenderer
        // This would be implemented with WebRTC PeerConnection
    }
    
    private fun resetCallState() {
        _uiState.value = CallUiState()
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    override fun onCleared() {
        super.onCleared()
        signalingClient?.cleanup()
    }
}