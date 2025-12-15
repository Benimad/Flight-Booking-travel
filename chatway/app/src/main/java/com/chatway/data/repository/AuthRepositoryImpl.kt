package com.chatway.data.repository

import android.app.Activity
import com.chatway.domain.repository.AuthRepository
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Complete Firebase Authentication Repository Implementation
 * Supports:
 * - Email & Password authentication
 * - Phone number OTP authentication
 * - Session management
 * - Password reset
 * - Email verification
 */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth
) : AuthRepository {

    // ═══════════════════════════════════════════════════════════════════════
    // 📧 EMAIL & PASSWORD AUTHENTICATION
    // ═══════════════════════════════════════════════════════════════════════

    override suspend fun signUp(email: String, password: String): Result<AuthResult> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            Result.success(result)
        } catch (e: FirebaseAuthWeakPasswordException) {
            Result.failure(Exception("weak-password: Password should be at least 6 characters"))
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Result.failure(Exception("invalid-email: Please enter a valid email address"))
        } catch (e: FirebaseAuthUserCollisionException) {
            Result.failure(Exception("email-already-in-use: An account with this email already exists"))
        } catch (e: Exception) {
            Result.failure(Exception("Registration failed: ${e.message}"))
        }
    }

    override suspend fun signIn(email: String, password: String): Result<AuthResult> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            Result.success(result)
        } catch (e: FirebaseAuthInvalidUserException) {
            Result.failure(Exception("user-not-found: No account found with this email"))
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Result.failure(Exception("invalid-credential: Invalid email or password"))
        } catch (e: Exception) {
            Result.failure(Exception("Login failed: ${e.message}"))
        }
    }

    override suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: FirebaseAuthInvalidUserException) {
            Result.failure(Exception("user-not-found: No account found with this email"))
        } catch (e: Exception) {
            Result.failure(Exception("Failed to send reset email: ${e.message}"))
        }
    }

    override suspend fun signOut() {
        auth.signOut()
    }

    fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }

    override fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }

    override fun getCurrentUserEmail(): String? {
        return auth.currentUser?.email
    }

    override fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    override suspend fun updateProfile(displayName: String?, photoUrl: String?): Result<Unit> {
        return try {
            val user = auth.currentUser
                ?: return Result.failure(Exception("No user logged in"))
            val profileUpdates = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                .apply {
                    displayName?.let { setDisplayName(it) }
                    photoUrl?.let { setPhotoUri(android.net.Uri.parse(it)) }
                }
                .build()
            user.updateProfile(profileUpdates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Failed to update profile: ${e.message}"))
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 📱 PHONE NUMBER OTP AUTHENTICATION
    // ═══════════════════════════════════════════════════════════════════════

    private var storedVerificationId: String? = null
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null

    /**
     * Start phone number verification process
     * Sends OTP to the provided phone number
     */
    suspend fun startPhoneVerification(
        phoneNumber: String,
        activity: Activity,
        onCodeSent: (String) -> Unit,
        onVerificationCompleted: (PhoneAuthCredential) -> Unit,
        onVerificationFailed: (String) -> Unit
    ) {
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                // Auto-verification (instant verification)
                onVerificationCompleted(credential)
            }

            override fun onVerificationFailed(e: FirebaseException) {
                val errorMessage = when (e) {
                    is FirebaseAuthInvalidCredentialsException ->
                        "Invalid phone number format"

                    is com.google.firebase.FirebaseTooManyRequestsException ->
                        "Too many requests. Please try again later"

                    else -> e.message ?: "Verification failed"
                }
                onVerificationFailed(errorMessage)
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                // Save verification ID and resend token for later use
                storedVerificationId = verificationId
                resendToken = token
                onCodeSent(verificationId)
            }
        }

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    /**
     * Verify the OTP code entered by user
     */
    suspend fun verifyOtpCode(
        verificationId: String,
        code: String
    ): Result<AuthResult> {
        return try {
            val credential = PhoneAuthProvider.getCredential(verificationId, code)
            val result = auth.signInWithCredential(credential).await()
            Result.success(result)
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Result.failure(Exception("Invalid OTP code"))
        } catch (e: Exception) {
            Result.failure(Exception("Verification failed: ${e.message}"))
        }
    }

    /**
     * Resend OTP code
     */
    suspend fun resendOtpCode(
        phoneNumber: String,
        activity: Activity,
        onCodeSent: (String) -> Unit,
        onVerificationFailed: (String) -> Unit
    ) {
        val token = resendToken
        if (token == null) {
            onVerificationFailed("Cannot resend code. Please start verification again.")
            return
        }

        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                // Handle if needed
            }

            override fun onVerificationFailed(e: FirebaseException) {
                onVerificationFailed(e.message ?: "Resend failed")
            }

            override fun onCodeSent(
                verificationId: String,
                newToken: PhoneAuthProvider.ForceResendingToken
            ) {
                storedVerificationId = verificationId
                resendToken = newToken
                onCodeSent(verificationId)
            }
        }

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .setForceResendingToken(token)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    /**
     * Link phone number to existing email account
     */
    suspend fun linkPhoneToAccount(credential: PhoneAuthCredential): Result<AuthResult> {
        return try {
            val user = auth.currentUser
                ?: return Result.failure(Exception("No user logged in"))
            val result = user.linkWithCredential(credential).await()
            Result.success(result)
        } catch (e: FirebaseAuthUserCollisionException) {
            Result.failure(Exception("Phone number already linked to another account"))
        } catch (e: Exception) {
            Result.failure(Exception("Failed to link phone: ${e.message}"))
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 📨 EMAIL VERIFICATION
    // ═══════════════════════════════════════════════════════════════════════

    suspend fun sendEmailVerification(): Result<Unit> {
        return try {
            val user = auth.currentUser
                ?: return Result.failure(Exception("No user logged in"))
            user.sendEmailVerification().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Failed to send verification email: ${e.message}"))
        }
    }

    fun isEmailVerified(): Boolean {
        return auth.currentUser?.isEmailVerified ?: false
    }

    suspend fun reloadUser(): Result<Unit> {
        return try {
            auth.currentUser?.reload()?.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 🔐 ACCOUNT MANAGEMENT
    // ═══════════════════════════════════════════════════════════════════════

    suspend fun updateEmail(newEmail: String): Result<Unit> {
        return try {
            val user = auth.currentUser
                ?: return Result.failure(Exception("No user logged in"))
            user.verifyBeforeUpdateEmail(newEmail).await()
            Result.success(Unit)
        } catch (e: FirebaseAuthRecentLoginRequiredException) {
            Result.failure(Exception("Please re-authenticate before changing email"))
        } catch (e: Exception) {
            Result.failure(Exception("Failed to update email: ${e.message}"))
        }
    }

    suspend fun updatePassword(newPassword: String): Result<Unit> {
        return try {
            val user = auth.currentUser
                ?: return Result.failure(Exception("No user logged in"))
            user.updatePassword(newPassword).await()
            Result.success(Unit)
        } catch (e: FirebaseAuthWeakPasswordException) {
            Result.failure(Exception("Password should be at least 6 characters"))
        } catch (e: FirebaseAuthRecentLoginRequiredException) {
            Result.failure(Exception("Please re-authenticate before changing password"))
        } catch (e: Exception) {
            Result.failure(Exception("Failed to update password: ${e.message}"))
        }
    }

    suspend fun reauthenticate(email: String, password: String): Result<Unit> {
        return try {
            val user = auth.currentUser
                ?: return Result.failure(Exception("No user logged in"))
            val credential = EmailAuthProvider.getCredential(email, password)
            user.reauthenticate(credential).await()
            Result.success(Unit)
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Result.failure(Exception("Invalid credentials"))
        } catch (e: Exception) {
            Result.failure(Exception("Re-authentication failed: ${e.message}"))
        }
    }

    suspend fun deleteAccount(): Result<Unit> {
        return try {
            val user = auth.currentUser
                ?: return Result.failure(Exception("No user logged in"))
            user.delete().await()
            Result.success(Unit)
        } catch (e: FirebaseAuthRecentLoginRequiredException) {
            Result.failure(Exception("Please re-authenticate before deleting account"))
        } catch (e: Exception) {
            Result.failure(Exception("Failed to delete account: ${e.message}"))
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 👁️ AUTH STATE OBSERVER
    // ═══════════════════════════════════════════════════════════════════════

    fun observeAuthState(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 🔧 UTILITY METHODS
    // ═══════════════════════════════════════════════════════════════════════

    fun getUserEmail(): String? = auth.currentUser?.email

    fun getUserPhoneNumber(): String? = auth.currentUser?.phoneNumber

    fun getUserDisplayName(): String? = auth.currentUser?.displayName

    fun getUserPhotoUrl(): String? = auth.currentUser?.photoUrl?.toString()

    fun getAuthProviders(): List<String> {
        return auth.currentUser?.providerData?.map { it.providerId } ?: emptyList()
    }

    fun isLinkedWithPhone(): Boolean {
        return auth.currentUser?.providerData?.any {
            it.providerId == PhoneAuthProvider.PROVIDER_ID
        } ?: false
    }

    fun isLinkedWithEmail(): Boolean {
        return auth.currentUser?.providerData?.any {
            it.providerId == EmailAuthProvider.PROVIDER_ID
        } ?: false
    }
}
