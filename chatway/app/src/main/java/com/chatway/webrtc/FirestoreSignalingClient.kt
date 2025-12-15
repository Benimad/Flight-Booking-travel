package com.chatway.webrtc

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await
import org.webrtc.IceCandidate
import org.webrtc.SessionDescription
import java.util.UUID

data class SignalingMessage(
    val id: String = "",
    val from: String = "",
    val to: String = "",
    val type: String = "",
    val data: Map<String, Any> = emptyMap(),
    val timestamp: Long = System.currentTimeMillis()
)

class FirestoreSignalingClient(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val currentUserId: String
) {
    private var callDocumentListener: ListenerRegistration? = null
    private var candidatesListener: ListenerRegistration? = null
    
    private val _incomingCall = MutableStateFlow<SignalingMessage?>(null)
    val incomingCall: StateFlow<SignalingMessage?> = _incomingCall
    
    private val _remoteSessionDescription = MutableStateFlow<SessionDescription?>(null)
    val remoteSessionDescription: StateFlow<SessionDescription?> = _remoteSessionDescription
    
    private val _remoteIceCandidate = MutableStateFlow<IceCandidate?>(null)
    val remoteIceCandidate: StateFlow<IceCandidate?> = _remoteIceCandidate
    
    private val _callEnded = MutableStateFlow(false)
    val callEnded: StateFlow<Boolean> = _callEnded
    
    companion object {
        private const val TAG = "FirestoreSignaling"
        private const val CALLS_COLLECTION = "calls"
        private const val CANDIDATES_COLLECTION = "candidates"
        
        // Message types
        const val TYPE_OFFER = "offer"
        const val TYPE_ANSWER = "answer"
        const val TYPE_ICE_CANDIDATE = "ice_candidate"
        const val TYPE_CALL_INVITE = "call_invite"
        const val TYPE_CALL_ACCEPT = "call_accept"
        const val TYPE_CALL_REJECT = "call_reject"
        const val TYPE_CALL_END = "call_end"
    }
    
    suspend fun initiateCall(
        targetUserId: String,
        isVideo: Boolean
    ): String {
        val callId = UUID.randomUUID().toString()
        
        val callData = mapOf(
            "id" to callId,
            "caller" to currentUserId,
            "callee" to targetUserId,
            "isVideo" to isVideo,
            "status" to "ringing",
            "createdAt" to System.currentTimeMillis()
        )
        
        // Create call document
        firestore.collection(CALLS_COLLECTION)
            .document(callId)
            .set(callData)
            .await()
        
        // Send call invitation message
        sendSignalingMessage(
            callId = callId,
            targetUserId = targetUserId,
            type = TYPE_CALL_INVITE,
            data = mapOf(
                "isVideo" to isVideo,
                "callId" to callId
            )
        )
        
        return callId
    }
    
    suspend fun acceptCall(callId: String) {
        // Update call status
        firestore.collection(CALLS_COLLECTION)
            .document(callId)
            .update("status", "accepted")
            .await()
        
        // Get caller ID
        val callDoc = firestore.collection(CALLS_COLLECTION)
            .document(callId)
            .get()
            .await()
        
        val callerId = callDoc.getString("caller") ?: return
        
        sendSignalingMessage(
            callId = callId,
            targetUserId = callerId,
            type = TYPE_CALL_ACCEPT,
            data = mapOf("callId" to callId)
        )
    }
    
    suspend fun rejectCall(callId: String) {
        // Update call status
        firestore.collection(CALLS_COLLECTION)
            .document(callId)
            .update("status", "rejected")
            .await()
        
        // Get caller ID
        val callDoc = firestore.collection(CALLS_COLLECTION)
            .document(callId)
            .get()
            .await()
        
        val callerId = callDoc.getString("caller") ?: return
        
        sendSignalingMessage(
            callId = callId,
            targetUserId = callerId,
            type = TYPE_CALL_REJECT,
            data = mapOf("callId" to callId)
        )
    }
    
    suspend fun endCall(callId: String, targetUserId: String) {
        // Update call status
        firestore.collection(CALLS_COLLECTION)
            .document(callId)
            .update("status", "ended", "endedAt", System.currentTimeMillis())
            .await()
        
        sendSignalingMessage(
            callId = callId,
            targetUserId = targetUserId,
            type = TYPE_CALL_END,
            data = mapOf("callId" to callId)
        )
        
        cleanup()
    }
    
    suspend fun sendOffer(
        callId: String,
        targetUserId: String,
        sessionDescription: SessionDescription
    ) {
        sendSignalingMessage(
            callId = callId,
            targetUserId = targetUserId,
            type = TYPE_OFFER,
            data = mapOf(
                "sdp" to sessionDescription.description,
                "type" to sessionDescription.type.canonicalForm()
            )
        )
    }
    
    suspend fun sendAnswer(
        callId: String,
        targetUserId: String,
        sessionDescription: SessionDescription
    ) {
        sendSignalingMessage(
            callId = callId,
            targetUserId = targetUserId,
            type = TYPE_ANSWER,
            data = mapOf(
                "sdp" to sessionDescription.description,
                "type" to sessionDescription.type.canonicalForm()
            )
        )
    }
    
    suspend fun sendIceCandidate(
        callId: String,
        targetUserId: String,
        iceCandidate: IceCandidate
    ) {
        val candidateData = mapOf(
            "callId" to callId,
            "from" to currentUserId,
            "to" to targetUserId,
            "candidate" to iceCandidate.sdp,
            "sdpMid" to iceCandidate.sdpMid,
            "sdpMLineIndex" to iceCandidate.sdpMLineIndex,
            "timestamp" to System.currentTimeMillis()
        )
        
        firestore.collection(CALLS_COLLECTION)
            .document(callId)
            .collection(CANDIDATES_COLLECTION)
            .add(candidateData)
            .await()
    }
    
    private suspend fun sendSignalingMessage(
        callId: String,
        targetUserId: String,
        type: String,
        data: Map<String, Any>
    ) {
        val message = SignalingMessage(
            id = UUID.randomUUID().toString(),
            from = currentUserId,
            to = targetUserId,
            type = type,
            data = data
        )
        
        // Send message to user's messages subcollection
        firestore.collection("users")
            .document(targetUserId)
            .collection("signaling_messages")
            .document(message.id)
            .set(message)
            .await()
    }
    
    fun startListeningForIncomingCalls() {
        // Listen for incoming signaling messages
        firestore.collection("users")
            .document(currentUserId)
            .collection("signaling_messages")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error listening for signaling messages", error)
                    return@addSnapshotListener
                }
                
                snapshot?.documentChanges?.forEach { change ->
                    if (change.type == com.google.firebase.firestore.DocumentChange.Type.ADDED) {
                        val message = change.document.toObject(SignalingMessage::class.java)
                        handleSignalingMessage(message)
                        
                        // Delete the message after processing
                        change.document.reference.delete()
                    }
                }
            }
    }
    
    fun startListeningForCall(callId: String) {
        // Listen for call status changes
        callDocumentListener = firestore.collection(CALLS_COLLECTION)
            .document(callId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error listening for call updates", error)
                    return@addSnapshotListener
                }
                
                val status = snapshot?.getString("status")
                if (status == "ended" || status == "rejected") {
                    _callEnded.value = true
                }
            }
        
        // Listen for ICE candidates
        candidatesListener = firestore.collection(CALLS_COLLECTION)
            .document(callId)
            .collection(CANDIDATES_COLLECTION)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error listening for ICE candidates", error)
                    return@addSnapshotListener
                }
                
                snapshot?.documentChanges?.forEach { change ->
                    if (change.type == com.google.firebase.firestore.DocumentChange.Type.ADDED) {
                        val data = change.document.data
                        val from = data["from"] as? String
                        
                        // Only process candidates from the remote peer
                        if (from != currentUserId) {
                            val candidate = data["candidate"] as? String
                            val sdpMid = data["sdpMid"] as? String
                            val sdpMLineIndex = (data["sdpMLineIndex"] as? Long)?.toInt() ?: 0
                            
                            if (candidate != null && sdpMid != null) {
                                val iceCandidate = IceCandidate(sdpMid, sdpMLineIndex, candidate)
                                _remoteIceCandidate.value = iceCandidate
                            }
                        }
                    }
                }
            }
    }
    
    private fun handleSignalingMessage(message: SignalingMessage) {
        Log.d(TAG, "Received signaling message: ${message.type} from ${message.from}")
        
        when (message.type) {
            TYPE_CALL_INVITE -> {
                _incomingCall.value = message
            }
            
            TYPE_CALL_ACCEPT -> {
                // Call was accepted, start WebRTC connection
                Log.d(TAG, "Call accepted by ${message.from}")
            }
            
            TYPE_CALL_REJECT -> {
                // Call was rejected
                Log.d(TAG, "Call rejected by ${message.from}")
                _callEnded.value = true
            }
            
            TYPE_CALL_END -> {
                // Call ended
                Log.d(TAG, "Call ended by ${message.from}")
                _callEnded.value = true
            }
            
            TYPE_OFFER -> {
                val sdp = message.data["sdp"] as? String
                val type = message.data["type"] as? String
                
                if (sdp != null && type != null) {
                    val sessionDescription = SessionDescription(
                        SessionDescription.Type.fromCanonicalForm(type),
                        sdp
                    )
                    _remoteSessionDescription.value = sessionDescription
                }
            }
            
            TYPE_ANSWER -> {
                val sdp = message.data["sdp"] as? String
                val type = message.data["type"] as? String
                
                if (sdp != null && type != null) {
                    val sessionDescription = SessionDescription(
                        SessionDescription.Type.fromCanonicalForm(type),
                        sdp
                    )
                    _remoteSessionDescription.value = sessionDescription
                }
            }
        }
    }
    
    fun cleanup() {
        callDocumentListener?.remove()
        candidatesListener?.remove()
        callDocumentListener = null
        candidatesListener = null
        
        _incomingCall.value = null
        _remoteSessionDescription.value = null
        _remoteIceCandidate.value = null
        _callEnded.value = false
    }
}