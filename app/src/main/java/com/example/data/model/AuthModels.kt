package com.example.data.model

enum class UserRole {
    PATIENT_FAMILY,
    NURSE_PROVIDER,
    ADMIN
}

data class User(
    val id: String = "",
    val fullName: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val role: UserRole = UserRole.PATIENT_FAMILY,
    val governorate: String = "القاهرة - Cairo",
    val syndicateId: String? = null,
    val isVerified: Boolean = true,
    val isOnline: Boolean = true
)

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class CodeSent(val verificationId: String) : AuthState()
    object Verified : AuthState()
    data class Error(val message: String) : AuthState()
    data class Authenticated(val user: User) : AuthState()
    object Unauthenticated : AuthState()
}

object EgyptianData {
    val governorates = listOf(
        "القاهرة - Cairo",
        "الجيزة - Giza",
        "الإسكندرية - Alexandria",
        "القليوبية - Qalyubia",
        "الشرقية - Sharqia",
        "الدقهلية - Dakahlia",
        "الغربية - Gharbia",
        "المنوفية - Monufia",
        "البحيرة - Beheira",
        "الإسماعيلية - Ismailia",
        "السويس - Suez",
        "بورسعيد - Port Said",
        "الفيوم - Fayoum",
        "بني سويف - Beni Suef",
        "المنيا - Minya",
        "أسيوط - Asyut",
        "سوهاج - Sohag",
        "قنا - Qena",
        "الأقصر - Luxor",
        "أسوان - Aswan"
    )

    data class NursingCategory(
        val id: String,
        val titleAr: String,
        val titleEn: String,
        val descAr: String,
        val descEn: String,
        val iconRes: String = "ic_health"
    )

    val categories = listOf(
        NursingCategory(
            id = "elderly_care",
            titleAr = "رعاية كبار السن",
            titleEn = "Elderly Home Care",
            descAr = "متابعة يومية، قياس العلامات الحيوية والنظافة الشخصية",
            descEn = "Daily companionship, vital signs monitoring & personal hygiene"
        ),
        NursingCategory(
            id = "post_surgical",
            titleAr = "تمريض بعد العمليات",
            titleEn = "Post-Surgical Care",
            descAr = "رعاية الجروح المتقدمة، متابعة الخياطة وقسطرة البول",
            descEn = "Advanced wound dressing, suture removal & catheter care"
        ),
        NursingCategory(
            id = "iv_injection",
            titleAr = "حقن ومحاليل وريدية",
            titleEn = "IV & Injection Therapy",
            descAr = "إعطاء الكانيولا، المحاليل المغذية والحقن العضلية والوريدية",
            descEn = "Cannula placement, IV fluids & intramuscular injections"
        ),
        NursingCategory(
            id = "wound_care",
            titleAr = "غيار الجروح والحروق",
            titleEn = "Wound & Burn Dressing",
            descAr = "تعقيم الجروح المعقدة والقدم السكري بأساليب طبية معتمدة",
            descEn = "Sterile dressing for diabetic foot, burns & surgical wounds"
        ),
        NursingCategory(
            id = "chronic_care",
            titleAr = "متابعة الأمراض المزمنة",
            titleEn = "Chronic Disease Care",
            descAr = "متابعة مرضى السكري، الضغط، وأمراض القلب بانتظام",
            descEn = "Regular monitoring for diabetes, hypertension & cardiac patients"
        ),
        NursingCategory(
            id = "pediatric_nursing",
            titleAr = "تمريض حديثي الولادة",
            titleEn = "Pediatric & Neonatal",
            descAr = "رعاية الأطفال والمبتسرين والعناية بالصفراء المنزلية",
            descEn = "Specialized newborn care, phototherapy & pediatric assistance"
        )
    )

    data class NursePreview(
        val nameAr: String,
        val nameEn: String,
        val syndicateId: String,
        val specializationAr: String,
        val specializationEn: String,
        val governorateAr: String,
        val governorateEn: String,
        val rating: Float,
        val experienceYears: Int,
        val completedVisits: Int
    )

    val sampleNurses = listOf(
        NursePreview(
            nameAr = "م. مريم هاني السعيد",
            nameEn = "RN. Maryam Hany",
            syndicateId = "EG-NUR-884920",
            specializationAr = "أخصائية عناية مركزة وتمريض جراحي",
            specializationEn = "ICU & Surgical Care Specialist",
            governorateAr = "القاهرة (مدينة نصر)",
            governorateEn = "Cairo (Nasr City)",
            rating = 4.9f,
            experienceYears = 7,
            completedVisits = 342
        ),
        NursePreview(
            nameAr = "م. أحمد محمود إبراهيم",
            nameEn = "RN. Ahmed Mahmoud",
            syndicateId = "EG-NUR-772104",
            specializationAr = "أخصائي تمريض كبار السن ومحاليل وريدية",
            specializationEn = "Geriatric & IV Therapy Specialist",
            governorateAr = "الجيزة (الدقي)",
            governorateEn = "Giza (Dokki)",
            rating = 4.85f,
            experienceYears = 9,
            completedVisits = 518
        ),
        NursePreview(
            nameAr = "م. سارة فاروق علي",
            nameEn = "RN. Sarah Farouk",
            syndicateId = "EG-NUR-910382",
            specializationAr = "أخصائية رعاية حديثي الولادة والأطفال",
            specializationEn = "Pediatric & Neonatal Care Specialist",
            governorateAr = "الإسكندرية (سموحة)",
            governorateEn = "Alexandria (Smouha)",
            rating = 4.95f,
            experienceYears = 6,
            completedVisits = 289
        )
    )
}
