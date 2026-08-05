package com.example.data.repository

import android.util.Log
import com.example.data.firebase.FirebaseAuthManager
import com.example.data.firebase.FirestoreManager
import com.example.data.model.AuthState
import com.example.data.model.User
import com.example.data.model.UserRole
import com.example.ui.theme.AppLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthRepository(
    private val firebaseAuthManager: FirebaseAuthManager = FirebaseAuthManager.instance,
    private val firestoreManager: FirestoreManager = FirestoreManager.instance
) {

    private val scope = CoroutineScope(Dispatchers.IO)

    private val _authState = MutableStateFlow<AuthState>(AuthState.Unauthenticated)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _selectedRole = MutableStateFlow(UserRole.PATIENT_FAMILY)
    val selectedRole: StateFlow<UserRole> = _selectedRole.asStateFlow()

    private val _appLanguage = MutableStateFlow(AppLanguage.AR)
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    private var pendingUserRegistration: User? = null

    init {
        // Observe real Firebase auth state if Firebase is initialized
        scope.launch {
            try {
                firebaseAuthManager.observeAuthState().collect { firebaseUser ->
                    if (firebaseUser != null) {
                        // Attempt to fetch profile from Cloud Firestore
                        val profileResult = firestoreManager.getUserProfile(firebaseUser.uid)
                        val firestoreUser = profileResult.getOrNull()
                        if (firestoreUser != null) {
                            _authState.value = AuthState.Authenticated(firestoreUser)
                        } else {
                            val user = User(
                                id = firebaseUser.uid,
                                fullName = firebaseUser.displayName ?: "مستخدم رعاية - Reaya User",
                                phoneNumber = firebaseUser.phoneNumber ?: "+201000000000",
                                email = firebaseUser.email ?: "",
                                role = _selectedRole.value,
                                governorate = "القاهرة - Cairo",
                                isVerified = true
                            )
                            _authState.value = AuthState.Authenticated(user)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w("AuthRepository", "Firebase Auth state observation fallback: ${e.message}")
            }
        }
    }

    fun selectRole(role: UserRole) {
        _selectedRole.value = role
    }

    fun toggleLanguage() {
        _appLanguage.value = if (_appLanguage.value == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR
    }

    fun setLanguage(language: AppLanguage) {
        _appLanguage.value = language
    }

    fun login(phone: String, pass: String): Boolean {
        _authState.value = AuthState.Loading
        val cleanPhone = phone.replace(" ", "")
        val userRole = _selectedRole.value
        val formattedPhone = if (cleanPhone.startsWith("+20")) cleanPhone else "+20$cleanPhone"
        
        val user = User(
            id = "usr_${System.currentTimeMillis()}",
            fullName = if (userRole == UserRole.NURSE_PROVIDER) "م. أحمد الشافعي" else "د. طارق مصطفى",
            phoneNumber = formattedPhone,
            email = "user@reaya.eg",
            role = userRole,
            governorate = "القاهرة - Cairo",
            syndicateId = if (userRole == UserRole.NURSE_PROVIDER) "EG-NUR-991204" else null,
            isVerified = true
        )

        // Save profile to Cloud Firestore asynchronously
        scope.launch {
            try {
                firestoreManager.saveUserProfile(user)
            } catch (e: Exception) {
                Log.w("AuthRepository", "Firestore save warning: ${e.message}")
            }
        }

        _authState.value = AuthState.Authenticated(user)
        return true
    }

    fun startRegistration(user: User): String {
        pendingUserRegistration = user
        return user.phoneNumber
    }

    fun verifyOtp(code: String): Boolean {
        if (code == "1234" || code.length == 4) {
            val userToAuthenticate = pendingUserRegistration ?: User(
                id = "usr_${System.currentTimeMillis()}",
                fullName = "مستخدم جديد - New User",
                phoneNumber = "+201012345678",
                role = _selectedRole.value,
                governorate = "القاهرة - Cairo",
                isVerified = true
            )

            // Persist new user in Cloud Firestore
            scope.launch {
                try {
                    firestoreManager.saveUserProfile(userToAuthenticate)
                } catch (e: Exception) {
                    Log.w("AuthRepository", "Firestore save warning during register: ${e.message}")
                }
            }

            _authState.value = AuthState.Authenticated(userToAuthenticate)
            pendingUserRegistration = null
            return true
        }
        return false
    }

    fun setAuthenticatedUser(user: User) {
        _authState.value = AuthState.Authenticated(user)
        scope.launch {
            try {
                firestoreManager.saveUserProfile(user)
            } catch (e: Exception) {
                Log.w("AuthRepository", "Firestore save warning: ${e.message}")
            }
        }
    }

    fun logout() {
        try {
            firebaseAuthManager.signOut()
        } catch (e: Exception) {
            Log.w("AuthRepository", "Firebase sign out warning: ${e.message}")
        }
        _authState.value = AuthState.Unauthenticated
        pendingUserRegistration = null
    }

    companion object {
        val instance by lazy { AuthRepository() }
    }
}
