package com.example.data.repository

import android.net.Uri
import com.example.data.firebase.FirebaseStorageManager
import com.example.data.firebase.FirestoreManager
import com.example.data.firebase.NurseBooking
import com.example.data.model.EgyptianData

class NursingRepository(
    private val firestoreManager: FirestoreManager = FirestoreManager.instance,
    private val storageManager: FirebaseStorageManager = FirebaseStorageManager.instance
) {

    fun getCategories() = EgyptianData.categories

    fun getSampleNurses() = EgyptianData.sampleNurses

    suspend fun createHomeVisitBooking(
        patientId: String,
        patientName: String,
        patientPhone: String,
        categoryId: String,
        governorate: String,
        addressDetails: String,
        nurseId: String? = null
    ): Result<String> {
        val booking = NurseBooking(
            patientId = patientId,
            patientName = patientName,
            patientPhone = patientPhone,
            categoryId = categoryId,
            governorate = governorate,
            addressDetails = addressDetails,
            requestedNurseId = nurseId,
            status = "PENDING",
            timestamp = System.currentTimeMillis()
        )
        return firestoreManager.createBooking(booking)
    }

    suspend fun uploadSyndicateLicenseDocument(userId: String, fileUri: Uri): Result<String> {
        return storageManager.uploadSyndicateLicense(userId, fileUri)
    }

    suspend fun uploadProfilePicture(userId: String, fileUri: Uri): Result<String> {
        return storageManager.uploadProfileAvatar(userId, fileUri)
    }

    companion object {
        val instance by lazy { NursingRepository() }
    }
}
