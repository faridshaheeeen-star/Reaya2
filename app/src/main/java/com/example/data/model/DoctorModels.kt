package com.example.data.model

data class Doctor(
    val id: String,
    val name: String,
    val title: String,
    val specialty: String,
    val rating: Double,
    val reviewCount: Int,
    val governorate: String,
    val area: String,
    val experienceYears: Int,
    val pricePerVisit: String,
    val isAvailableToday: Boolean = true,
    val isSyndicateVerified: Boolean = true
)

sealed class DoctorsUiState {
    object Loading : DoctorsUiState()
    data class Success(
        val doctors: List<Doctor>,
        val filteredDoctors: List<Doctor>,
        val searchQuery: String = "",
        val selectedSpecialty: String? = null
    ) : DoctorsUiState()
    data class Error(val message: String) : DoctorsUiState()
}
