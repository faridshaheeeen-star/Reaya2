package com.example.data.firebase

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import com.example.data.model.User
import com.example.data.model.UserRole
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseException
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.util.concurrent.TimeUnit

class FirebaseAuthManager private constructor() {

    private val auth: FirebaseAuth? by lazy {
        try {
            FirebaseAuth.getInstance()
        } catch (e: Exception) {
            Log.w(TAG, "FirebaseAuth initialization warning: ${e.message}")
            null
        }
    }

    val currentUser: FirebaseUser?
        get() = auth?.currentUser

    fun observeAuthState(): Flow<FirebaseUser?> = callbackFlow {
        val firebaseAuth = auth
        if (firebaseAuth == null) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val listener = FirebaseAuth.AuthStateListener { authInstance ->
            trySend(authInstance.currentUser)
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    suspend fun signInAnonymously(): Result<FirebaseUser> {
        val firebaseAuth = auth ?: return Result.failure(IllegalStateException("FirebaseAuth uninitialized"))
        return try {
            val result = firebaseAuth.signInAnonymously().awaitTask()
            val user = result.user ?: throw IllegalStateException("FirebaseUser is null after sign in")
            Result.success(user)
        } catch (e: Exception) {
            Log.e(TAG, "Failed anonymous sign in", e)
            Result.failure(e)
        }
    }

    fun sendOtpCode(
        activity: Activity,
        phoneNumber: String,
        callbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks
    ) {
        val firebaseAuth = auth
        if (firebaseAuth == null) {
            callbacks.onVerificationFailed(FirebaseException("FirebaseAuth uninitialized"))
            return
        }

        val formattedPhone = if (phoneNumber.startsWith("+")) phoneNumber else "+20$phoneNumber"

        val options = PhoneAuthOptions.newBuilder(firebaseAuth)
            .setPhoneNumber(formattedPhone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    suspend fun signInWithPhoneCredential(credential: PhoneAuthCredential): Result<FirebaseUser> {
        val firebaseAuth = auth ?: return Result.failure(IllegalStateException("FirebaseAuth uninitialized"))
        return try {
            val result = firebaseAuth.signInWithCredential(credential).awaitTask()
            val user = result.user ?: throw IllegalStateException("FirebaseUser is null after phone auth")
            Result.success(user)
        } catch (e: Exception) {
            Log.e(TAG, "Failed phone credential sign in", e)
            Result.failure(e)
        }
    }

    suspend fun signInWithGoogle(context: Context, webClientId: String): Result<FirebaseUser> {
        val firebaseAuth = auth ?: return Result.failure(IllegalStateException("FirebaseAuth uninitialized"))
        return try {
            val credentialManager = CredentialManager.create(context)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(true)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result: GetCredentialResponse = credentialManager.getCredential(context, request)
            val credential = result.credential

            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val authCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
                val authResult: AuthResult = firebaseAuth.signInWithCredential(authCredential).awaitTask()
                val user = authResult.user ?: throw IllegalStateException("User is null after Google sign in")
                Result.success(user)
            } else {
                Result.failure(IllegalStateException("Invalid Google Credential type"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In via Credential Manager failed", e)
            Result.failure(e)
        }
    }

    fun signOut() {
        try {
            auth?.signOut()
        } catch (e: Exception) {
            Log.e(TAG, "Error during sign out", e)
        }
    }

    companion object {
        private const val TAG = "FirebaseAuthManager"

        val instance: FirebaseAuthManager by lazy { FirebaseAuthManager() }
    }
}
