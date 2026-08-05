package com.example.data.firebase

import android.net.Uri
import android.util.Log
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata

class FirebaseStorageManager private constructor() {

    private val storage: FirebaseStorage? by lazy {
        try {
            FirebaseStorage.getInstance()
        } catch (e: Exception) {
            Log.w(TAG, "Firebase Storage initialization warning: ${e.message}")
            null
        }
    }

    suspend fun uploadSyndicateLicense(userId: String, fileUri: Uri): Result<String> {
        return uploadFile("syndicate_licenses/$userId.jpg", fileUri, "image/jpeg")
    }

    suspend fun uploadProfileAvatar(userId: String, fileUri: Uri): Result<String> {
        return uploadFile("profile_avatars/$userId.jpg", fileUri, "image/jpeg")
    }

    suspend fun uploadMedicalReport(bookingId: String, fileName: String, fileUri: Uri, mimeType: String): Result<String> {
        return uploadFile("medical_reports/$bookingId/$fileName", fileUri, mimeType)
    }

    private suspend fun uploadFile(path: String, fileUri: Uri, mimeType: String): Result<String> {
        val storageRef = storage?.reference?.child(path)
            ?: return Result.failure(IllegalStateException("Firebase Storage uninitialized"))
        return try {
            val metadata = StorageMetadata.Builder()
                .setContentType(mimeType)
                .build()
            
            val uploadTask = storageRef.putFile(fileUri, metadata).awaitTask()
            val downloadUrl = storageRef.downloadUrl.awaitTask()
            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Log.e(TAG, "Failed to upload file to path: $path", e)
            Result.failure(e)
        }
    }

    companion object {
        private const val TAG = "FirebaseStorageManager"

        val instance: FirebaseStorageManager by lazy { FirebaseStorageManager() }
    }
}
