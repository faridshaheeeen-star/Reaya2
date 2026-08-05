package com.example.data.firebase

import android.util.Log
import com.example.data.model.EgyptianData
import com.example.data.model.User
import com.example.data.model.UserRole
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class NurseBooking(
    val id: String = "",
    val patientId: String = "",
    val patientName: String = "",
    val patientPhone: String = "",
    val categoryId: String = "",
    val governorate: String = "",
    val addressDetails: String = "",
    val requestedNurseId: String? = null,
    val status: String = "PENDING",
    val timestamp: Long = System.currentTimeMillis()
)

class FirestoreManager private constructor() {

    private val db: FirebaseFirestore? by lazy {
        try {
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            Log.w(TAG, "Firestore initialization warning: ${e.message}")
            null
        }
    }

    suspend fun saveUserProfile(user: User): Result<Unit> {
        val firestore = db ?: return Result.failure(IllegalStateException("Firestore uninitialized"))
        return try {
            val userMap = mapOf(
                "id" to user.id,
                "fullName" to user.fullName,
                "phoneNumber" to user.phoneNumber,
                "email" to user.email,
                "role" to user.role.name,
                "governorate" to user.governorate,
                "syndicateId" to user.syndicateId,
                "isVerified" to user.isVerified,
                "updatedAt" to System.currentTimeMillis()
            )
            firestore.collection("users").document(user.id)
                .set(userMap, SetOptions.merge())
                .awaitTask()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save user profile in Firestore", e)
            Result.failure(e)
        }
    }

    suspend fun getUserProfile(userId: String): Result<User?> {
        val firestore = db ?: return Result.failure(IllegalStateException("Firestore uninitialized"))
        return try {
            val snapshot = firestore.collection("users").document(userId).get().awaitTask()
            if (snapshot.exists()) {
                val data = snapshot.data
                val user = User(
                    id = snapshot.id,
                    fullName = data?.get("fullName") as? String ?: "",
                    phoneNumber = data?.get("phoneNumber") as? String ?: "",
                    email = data?.get("email") as? String ?: "",
                    role = try {
                        UserRole.valueOf(data?.get("role") as? String ?: UserRole.PATIENT_FAMILY.name)
                    } catch (e: Exception) {
                        UserRole.PATIENT_FAMILY
                    },
                    governorate = data?.get("governorate") as? String ?: "القاهرة - Cairo",
                    syndicateId = data?.get("syndicateId") as? String,
                    isVerified = data?.get("isVerified") as? Boolean ?: true
                )
                Result.success(user)
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch user profile", e)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<User?> = callbackFlow {
        val firestore = db
        if (firestore == null) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val listenerRegistration = firestore.collection("users").document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "User profile listener error", error)
                    trySend(null)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    val data = snapshot.data
                    val user = User(
                        id = snapshot.id,
                        fullName = data?.get("fullName") as? String ?: "",
                        phoneNumber = data?.get("phoneNumber") as? String ?: "",
                        email = data?.get("email") as? String ?: "",
                        role = try {
                            UserRole.valueOf(data?.get("role") as? String ?: UserRole.PATIENT_FAMILY.name)
                        } catch (e: Exception) {
                            UserRole.PATIENT_FAMILY
                        },
                        governorate = data?.get("governorate") as? String ?: "القاهرة - Cairo",
                        syndicateId = data?.get("syndicateId") as? String,
                        isVerified = data?.get("isVerified") as? Boolean ?: true
                    )
                    trySend(user)
                } else {
                    trySend(null)
                }
            }
        awaitClose { listenerRegistration.remove() }
    }

    suspend fun createBooking(booking: NurseBooking): Result<String> {
        val firestore = db ?: return Result.failure(IllegalStateException("Firestore uninitialized"))
        return try {
            val docRef = firestore.collection("bookings").document()
            val bookingMap = mapOf(
                "id" to docRef.id,
                "patientId" to booking.patientId,
                "patientName" to booking.patientName,
                "patientPhone" to booking.patientPhone,
                "categoryId" to booking.categoryId,
                "governorate" to booking.governorate,
                "addressDetails" to booking.addressDetails,
                "requestedNurseId" to booking.requestedNurseId,
                "status" to booking.status,
                "timestamp" to booking.timestamp
            )
            docRef.set(bookingMap).awaitTask()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create booking in Firestore", e)
            Result.failure(e)
        }
    }

    companion object {
        private const val TAG = "FirestoreManager"

        val instance: FirestoreManager by lazy { FirestoreManager() }
    }
}

// Suspend extension for Play Services Task to avoid external library dependency conflicts
internal suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { continuation ->
    addOnSuccessListener { result ->
        continuation.resume(result)
    }
    addOnFailureListener { exception ->
        continuation.resumeWithException(exception)
    }
    addOnCompleteListener {
        if (isCanceled) {
            continuation.cancel()
        }
    }
}
