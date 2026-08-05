package com.example.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AuthState
import com.example.data.model.User
import com.example.data.model.UserRole
import com.example.data.repository.AuthRepository
import com.example.ui.theme.AppLanguage
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val phone: String = "",
    val pass: String = "",
    val phoneError: String? = null,
    val passError: String? = null,
    val isLoading: Boolean = false
)

data class RegisterUiState(
    val fullName: String = "",
    val phone: String = "",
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
    private val repository: AuthRepository = AuthRepository.instance
) : ViewModel() {

    val authState: StateFlow<AuthState> = repository.authState
    val selectedRole: StateFlow<UserRole> = repository.selectedRole
    val appLanguage: StateFlow<AppLanguage> = repository.appLanguage

    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState: StateFlow<LoginUiState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow(RegisterUiState())
    val registerState: StateFlow<RegisterUiState> = _registerState.asStateFlow()

    private val _otpState = MutableStateFlow(OtpUiState())
    val otpState: StateFlow<OtpUiState> = _otpState.asStateFlow()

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

    fun validateAndLogin(onSuccess: () -> Unit) {
        val state = _loginState.value
        val cleanPhone = state.phone.replace(" ", "")
        
        var isValid = true
        var phoneErr: String? = null
        var passErr: String? = null

        if (cleanPhone.length < 10) {
            phoneErr = if (appLanguage.value == AppLanguage.AR) "يرجى إدخال رقم هاتف مصري صحيح" else "Please enter a valid Egyptian mobile number"
            isValid = false
        }
        if (state.pass.length < 6) {
            passErr = if (appLanguage.value == AppLanguage.AR) "كلمة المرور 6 أحرف على الأقل" else "Password must be at least 6 characters"
            isValid = false
        }

        if (!isValid) {
            _loginState.value = state.copy(phoneError = phoneErr, passError = passErr)
            return
        }

        _loginState.value = state.copy(isLoading = true)
        viewModelScope.launch {
            delay(600) // Realistic auth delay simulation
            _loginState.value = state.copy(isLoading = false)
            repository.login(state.phone, state.pass)
            onSuccess()
        }
    }

    fun validateAndRegister(onNavigateToOtp: (String) -> Unit) {
        val state = _registerState.value
        val role = selectedRole.value
        var isValid = true

        var nameErr: String? = null
        var phoneErr: String? = null
        var syndicateErr: String? = null
        var passErr: String? = null
        var termsErr: String? = null

        if (state.fullName.isBlank()) {
            nameErr = if (appLanguage.value == AppLanguage.AR) "يرجى إدخال الاسم بالكامل" else "Please enter your full name"
            isValid = false
        }

        val cleanPhone = state.phone.replace(" ", "")
        if (cleanPhone.length < 10) {
            phoneErr = if (appLanguage.value == AppLanguage.AR) "يرجى إدخال رقم هاتف مصري صحيح" else "Please enter a valid Egyptian phone number"
            isValid = false
        }

        if (role == UserRole.NURSE_PROVIDER && state.syndicateId.isBlank()) {
            syndicateErr = if (appLanguage.value == AppLanguage.AR) "يرجى إدخال رقم ترخيص النقابة" else "Please enter Nursing Syndicate license number"
            isValid = false
        }

        if (state.pass.length < 6) {
            passErr = if (appLanguage.value == AppLanguage.AR) "كلمة المرور 6 أحرف على الأقل" else "Password must be at least 6 characters"
            isValid = false
        }

        if (!state.agreedToTerms) {
            termsErr = if (appLanguage.value == AppLanguage.AR) "يجب الموافقة على الشروط" else "Must agree to terms"
            isValid = false
        }

        if (!isValid) {
            _registerState.value = state.copy(
                nameError = nameErr,
                phoneError = phoneErr,
                syndicateError = syndicateErr,
                passError = passErr,
                termsError = termsErr
            )
            return
        }

        _registerState.value = state.copy(isLoading = true)
        viewModelScope.launch {
            delay(600)
            _registerState.value = state.copy(isLoading = false)
            val newUser = User(
                fullName = state.fullName,
                phoneNumber = "+20${cleanPhone}",
                role = role,
                governorate = state.governorate,
                syndicateId = if (role == UserRole.NURSE_PROVIDER) state.syndicateId else null
            )
            val phone = repository.startRegistration(newUser)
            _otpState.value = OtpUiState(phone = phone, resendTimer = 30)
            startOtpTimer()
            onNavigateToOtp(phone)
        }
    }

    fun verifyOtp(onSuccess: () -> Unit) {
        val state = _otpState.value
        _otpState.value = state.copy(isLoading = true)
        viewModelScope.launch {
            delay(500)
            val verified = repository.verifyOtp(state.code)
            if (verified) {
                _otpState.value = state.copy(isLoading = false)
                onSuccess()
            } else {
                val err = if (appLanguage.value == AppLanguage.AR) "رمز غير صحيح. جرب 1234" else "Invalid OTP code. Try 1234"
                _otpState.value = state.copy(isLoading = false, error = err)
            }
        }
    }

    private fun startOtpTimer() {
        viewModelScope.launch {
            for (i in 30 downTo 0) {
                _otpState.value = _otpState.value.copy(resendTimer = i)
                delay(1000)
            }
        }
    }

    fun resendOtp() {
        _otpState.value = _otpState.value.copy(resendTimer = 30, error = null)
        startOtpTimer()
    }

    fun logout() {
        repository.logout()
        _loginState.value = LoginUiState()
        _registerState.value = RegisterUiState()
        _otpState.value = OtpUiState()
    }
}
