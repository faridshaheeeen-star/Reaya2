package com.example.ui.auth

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AuthState
import com.example.data.model.User
import com.example.data.model.UserRole
import com.example.data.repository.AuthRepository
import com.example.ui.theme.AppLanguage
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

data class LoginUiState(
    val phone: String = "+20",
    val pass: String = "",
    val phoneError: String? = null,
    val passError: String? = null,
    val isLoading: Boolean = false
)

data class RegisterUiState(
    val fullName: String = "",
    val phone: String = "+20",
    val governorate: String = "القاهرة - Cairo",
    val syndicateId: String = "",
    val pass: String = "",
    val agreedToTerms: Boolean = false,
    val nameError: String? = null,
    val phoneError: String? = null,
    val syndicateError: String? = null,
    val passError: String? = null,
    val termsError: String? = null,
    val isLoading: Boolean = false
)

data class OtpUiState(
    val code: String = "",
    val phone: String = "",
    val resendTimer: Int = 30,
    val error: String? = null,
    val isLoading: Boolean = false
)

class AuthViewModel(
    private val firebaseAuth: FirebaseAuth = try { FirebaseAuth.getInstance() } catch (e: Exception) { FirebaseAuth.getInstance() },
    private val repository: AuthRepository = AuthRepository.instance
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    val selectedRole: StateFlow<UserRole> = repository.selectedRole
    val appLanguage: StateFlow<AppLanguage> = repository.appLanguage

    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState: StateFlow<LoginUiState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow(RegisterUiState())
    val registerState: StateFlow<RegisterUiState> = _registerState.asStateFlow()

    private val _otpState = MutableStateFlow(OtpUiState())
    val otpState: StateFlow<OtpUiState> = _otpState.asStateFlow()

    private var verificationId: String? = null
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null

    init {
        viewModelScope.launch {
            repository.authState.collect { repoAuthState ->
                if (repoAuthState is AuthState.Authenticated) {
                    _authState.value = AuthState.Verified
                }
            }
        }
    }

    fun selectRole(role: UserRole) {
        repository.selectRole(role)
    }

    fun toggleLanguage() {
        repository.toggleLanguage()
    }

    fun onLoginPhoneChange(value: String) {
        _loginState.value = _loginState.value.copy(phone = value, phoneError = null)
    }

    fun onLoginPassChange(value: String) {
        _loginState.value = _loginState.value.copy(pass = value, passError = null)
    }

    fun onRegisterNameChange(value: String) {
        _registerState.value = _registerState.value.copy(fullName = value, nameError = null)
    }

    fun onRegisterPhoneChange(value: String) {
        _registerState.value = _registerState.value.copy(phone = value, phoneError = null)
    }

    fun onRegisterGovernorateChange(value: String) {
        _registerState.value = _registerState.value.copy(governorate = value)
    }

    fun onRegisterSyndicateChange(value: String) {
        _registerState.value = _registerState.value.copy(syndicateId = value, syndicateError = null)
    }

    fun onRegisterPassChange(value: String) {
        _registerState.value = _registerState.value.copy(pass = value, passError = null)
    }

    fun onRegisterTermsChange(value: Boolean) {
        _registerState.value = _registerState.value.copy(agreedToTerms = value, termsError = null)
    }

    fun onOtpCodeChange(value: String) {
        _otpState.value = _otpState.value.copy(code = value, error = null)
    }

    /**
     * إرسال رمز التحقق OTP باستخدام Firebase Phone Auth الحقيقي
     */
    fun sendOtp(phoneNumber: String, activity: Activity) {
        val rawPhone = phoneNumber.trim()
        if (rawPhone.isEmpty() || rawPhone == "+20") {
            _authState.value = AuthState.Error("برجاء إدخال رقم الهاتف - Please enter a valid phone number")
            _loginState.value = _loginState.value.copy(phoneError = "رقم الهاتف مطلوب")
            return
        }

        val formattedPhone = when {
            rawPhone.startsWith("+") -> rawPhone
            rawPhone.startsWith("0") -> "+20" + rawPhone.substring(1)
            rawPhone.startsWith("20") -> "+$rawPhone"
            else -> "+20$rawPhone"
        }

        if (formattedPhone.length < 11) {
            _authState.value = AuthState.Error("رقم الهاتف غير مكتمل - Invalid phone number length")
            _loginState.value = _loginState.value.copy(phoneError = "رقم هاتف غير صحيح")
            return
        }

        _authState.value = AuthState.Loading
        _loginState.value = _loginState.value.copy(isLoading = true, phoneError = null)
        _otpState.value = _otpState.value.copy(phone = formattedPhone, isLoading = true, error = null)

        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                signInWithPhoneAuthCredential(credential)
            }

            override fun onVerificationFailed(e: FirebaseException) {
                val errorMsg = e.localizedMessage ?: "فشل إرسال كود التحقق - OTP Verification Failed"
                _authState.value = AuthState.Error(errorMsg)
                _loginState.value = _loginState.value.copy(isLoading = false, phoneError = errorMsg)
                _otpState.value = _otpState.value.copy(isLoading = false, error = errorMsg)
            }

            override fun onCodeSent(
                verId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                verificationId = verId
                resendToken = token
                _authState.value = AuthState.CodeSent(verId)
                _loginState.value = _loginState.value.copy(isLoading = false)
                _otpState.value = _otpState.value.copy(
                    phone = formattedPhone,
                    isLoading = false,
                    resendTimer = 60
                )
                startOtpTimer()
            }
        }

        try {
            val options = PhoneAuthOptions.newBuilder(firebaseAuth)
                .setPhoneNumber(formattedPhone)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(activity)
                .setCallbacks(callbacks)
                .build()

            PhoneAuthProvider.verifyPhoneNumber(options)
        } catch (e: Exception) {
            val errorMsg = e.localizedMessage ?: "حدث خطأ غير متوقع - Unexpected error occurred"
            _authState.value = AuthState.Error(errorMsg)
            _loginState.value = _loginState.value.copy(isLoading = false)
            _otpState.value = _otpState.value.copy(isLoading = false, error = errorMsg)
        }
    }

    /**
     * التحقق من كود الـ OTP المكون من 6 أرقام باستخدام Firebase Phone Auth
     */
    fun verifyOtp(code: String) {
        val cleanCode = code.trim()
        if (cleanCode.length != 6) {
            val errorMsg = "رمز التحقق يجب أن يتكون من 6 أرقام - OTP must be 6 digits"
            _authState.value = AuthState.Error(errorMsg)
            _otpState.value = _otpState.value.copy(error = errorMsg)
            return
        }

        val verId = verificationId
        if (verId == null) {
            val errorMsg = "لم يتم العثور على رمز التحقق، برجاء إعادة الإرسال - Verification ID missing, resend code"
            _authState.value = AuthState.Error(errorMsg)
            _otpState.value = _otpState.value.copy(error = errorMsg)
            return
        }

        _authState.value = AuthState.Loading
        _otpState.value = _otpState.value.copy(isLoading = true, error = null)

        try {
            val credential = PhoneAuthProvider.getCredential(verId, cleanCode)
            signInWithPhoneAuthCredential(credential)
        } catch (e: Exception) {
            val errorMsg = e.localizedMessage ?: "رمز التحقق غير صحيح - Invalid OTP"
            _authState.value = AuthState.Error(errorMsg)
            _otpState.value = _otpState.value.copy(isLoading = false, error = errorMsg)
        }
    }

    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential) {
        firebaseAuth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = task.result?.user
                    val user = User(
                        id = firebaseUser?.uid ?: "",
                        phoneNumber = firebaseUser?.phoneNumber ?: _otpState.value.phone,
                        fullName = firebaseUser?.displayName ?: _registerState.value.fullName.ifEmpty { "مستخدم رعاية - Reaya User" },
                        role = selectedRole.value,
                        governorate = _registerState.value.governorate
                    )
                    _authState.value = AuthState.Verified
                    repository.setAuthenticatedUser(user)
                    _otpState.value = _otpState.value.copy(isLoading = false)
                    _loginState.value = _loginState.value.copy(isLoading = false)
                } else {
                    val message = task.exception?.localizedMessage ?: "رمز التحقق غير صحيح - Invalid OTP code"
                    _authState.value = AuthState.Error(message)
                    _otpState.value = _otpState.value.copy(isLoading = false, error = message)
                    _loginState.value = _loginState.value.copy(isLoading = false)
                }
            }
    }

    fun startOtpTimer() {
        viewModelScope.launch {
            while (_otpState.value.resendTimer > 0) {
                delay(1000)
                _otpState.value = _otpState.value.copy(resendTimer = _otpState.value.resendTimer - 1)
            }
        }
    }

    fun resendOtp(activity: Activity? = null) {
        val phone = _otpState.value.phone
        if (phone.isNotEmpty() && activity != null) {
            sendOtp(phone, activity)
        } else {
            _otpState.value = _otpState.value.copy(resendTimer = 60, error = null)
            startOtpTimer()
        }
    }

    fun resetAuthState() {
        _authState.value = AuthState.Idle
    }

    fun logout() {
        try {
            firebaseAuth.signOut()
        } catch (_: Exception) {}
        repository.logout()
        _loginState.value = LoginUiState()
        _registerState.value = RegisterUiState()
        _otpState.value = OtpUiState()
        _authState.value = AuthState.Idle
    }
}
