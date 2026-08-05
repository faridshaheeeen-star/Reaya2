package com.example.ui.doctors

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Doctor
import com.example.data.model.DoctorsUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DoctorsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<DoctorsUiState>(DoctorsUiState.Loading)
    val uiState: StateFlow<DoctorsUiState> = _uiState.asStateFlow()

    private val allDoctors = listOf(
        Doctor(
            id = "doc_1",
            name = "د. أحمد محمود الشريف",
            title = "استشاري ورئيس قسم",
            specialty = "تمريض عناية مركزة ورعاية حرجة",
            rating = 4.9,
            reviewCount = 142,
            governorate = "القاهرة",
            area = "مدينة نصر",
            experienceYears = 12,
            pricePerVisit = "350 ج.م",
            isAvailableToday = true,
            isSyndicateVerified = true
        ),
        Doctor(
            id = "doc_2",
            name = "د. سارة عبد الرحمن",
            title = "أخصائي أول",
            specialty = "علاج طبيعي وتأهيل حركي",
            rating = 4.8,
            reviewCount = 98,
            governorate = "الجيزة",
            area = "الدقي والمهندسين",
            experienceYears = 9,
            pricePerVisit = "300 ج.م",
            isAvailableToday = true,
            isSyndicateVerified = true
        ),
        Doctor(
            id = "doc_3",
            name = "د. محمد مصطفى كمال",
            title = "استشاري تمريض منزلي",
            specialty = "تمريض كبار السن والأمراض المزمنة",
            rating = 5.0,
            reviewCount = 210,
            governorate = "القاهرة",
            area = "المعادي والتحرير",
            experienceYears = 15,
            pricePerVisit = "400 ج.م",
            isAvailableToday = false,
            isSyndicateVerified = true
        ),
        Doctor(
            id = "doc_4",
            name = "د. مروة حسام الدين",
            title = "أخصائي رعاية أطفال",
            specialty = "طب الأطفال ورعاية حديثي الولادة",
            rating = 4.7,
            reviewCount = 85,
            governorate = "الإسكندرية",
            area = "سموحة وشاطبي",
            experienceYears = 7,
            pricePerVisit = "280 ج.م",
            isAvailableToday = true,
            isSyndicateVerified = true
        ),
        Doctor(
            id = "doc_5",
            name = "د. طارق العوضي",
            title = "استشاري باطنة ورعاية منزلية",
            specialty = "طب باطنية ورعاية عامة",
            rating = 4.9,
            reviewCount = 176,
            governorate = "القاهرة",
            area = "مصر الجديدة",
            experienceYears = 14,
            pricePerVisit = "450 ج.م",
            isAvailableToday = true,
            isSyndicateVerified = true
        ),
        Doctor(
            id = "doc_6",
            name = "د. نورهان مجدي",
            title = "أخصائي تمريض جراحي",
            specialty = "غيارات جراحية وتأريض جروح",
            rating = 4.8,
            reviewCount = 64,
            governorate = "الجيزة",
            area = "6 أكتوبر",
            experienceYears = 6,
            pricePerVisit = "250 ج.م",
            isAvailableToday = true,
            isSyndicateVerified = true
        )
    )

    val specialtiesList = listOf(
        "الكل",
        "تمريض عناية مركزة ورعاية حرجة",
        "علاج طبيعي وتأهيل حركي",
        "تمريض كبار السن والأمراض المزمنة",
        "طب الأطفال ورعاية حديثي الولادة",
        "طب باطنية ورعاية عامة",
        "غيارات جراحية وتأريض جروح"
    )

    init {
        loadDoctors()
    }

    fun loadDoctors() {
        viewModelScope.launch {
            _uiState.value = DoctorsUiState.Loading
            delay(600) // Realistic network simulation
            _uiState.value = DoctorsUiState.Success(
                doctors = allDoctors,
                filteredDoctors = allDoctors
            )
        }
    }

    fun onSearchQueryChange(query: String) {
        val currentState = _uiState.value
        if (currentState is DoctorsUiState.Success) {
            val filtered = filterDoctorsList(allDoctors, query, currentState.selectedSpecialty)
            _uiState.value = currentState.copy(
                searchQuery = query,
                filteredDoctors = filtered
            )
        }
    }

    fun onSpecialtySelect(specialty: String?) {
        val currentState = _uiState.value
        if (currentState is DoctorsUiState.Success) {
            val selected = if (specialty == "الكل" || specialty == null) null else specialty
            val filtered = filterDoctorsList(allDoctors, currentState.searchQuery, selected)
            _uiState.value = currentState.copy(
                selectedSpecialty = selected,
                filteredDoctors = filtered
            )
        }
    }

    private fun filterDoctorsList(
        list: List<Doctor>,
        query: String,
        specialty: String?
    ): List<Doctor> {
        return list.filter { doctor ->
            val matchesQuery = query.isBlank() ||
                    doctor.name.contains(query, ignoreCase = true) ||
                    doctor.specialty.contains(query, ignoreCase = true) ||
                    doctor.governorate.contains(query, ignoreCase = true) ||
                    doctor.area.contains(query, ignoreCase = true)

            val matchesSpecialty = specialty == null || doctor.specialty == specialty

            matchesQuery && matchesSpecialty
        }
    }

    fun retry() {
        loadDoctors()
    }
}
