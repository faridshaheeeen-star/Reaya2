package com.example.ui.auth

import android.app.Activity
import android.content.ContextWrapper
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.AuthState
import com.example.ui.components.OTPInputField
import com.example.ui.components.ReayaTopBar
import com.example.ui.theme.AppLanguage

@Composable
fun OtpScreen(
    viewModel: AuthViewModel,
    currentLanguage: AppLanguage = AppLanguage.AR,
    onBackClick: () -> Unit = {},
    onVerifiedSuccess: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val authState by viewModel.authState.collectAsState()
    val otpState by viewModel.otpState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val activity = remember(context) {
        var ctx = context
        while (ctx is ContextWrapper) {
            if (ctx is Activity) break
            ctx = ctx.baseContext
        }
        ctx as? Activity
    }

    LaunchedEffect(authState) {
        when (val state = authState) {
            is AuthState.Verified -> {
                Toast.makeText(context, "تم التحقق بنجاح! - Verification Successful", Toast.LENGTH_SHORT).show()
                onVerifiedSuccess()
            }
            is AuthState.Error -> {
                snackbarHostState.showSnackbar(state.message)
            }
            else -> {}
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = modifier.testTag("otp_screen"),
            topBar = {
                ReayaTopBar(
                    onBackClick = onBackClick,
                    currentLanguage = currentLanguage,
                    onToggleLanguage = { viewModel.toggleLanguage() }
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (currentLanguage == AppLanguage.AR) "إدخال رمز التحقق (OTP)" else "Enter Verification Code",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (currentLanguage == AppLanguage.AR)
                            "تم إرسال رمز مكون من 6 أرقام إلى الرقم:\n${otpState.phone.ifEmpty { "+20XXXXXXXXXX" }}"
                        else
                            "Enter the 6-digit verification code sent to:\n${otpState.phone.ifEmpty { "+20XXXXXXXXXX" }}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // 6-Digit OTP Field
                    OTPInputField(
                        code = otpState.code,
                        onCodeChange = { viewModel.onOtpCodeChange(it) },
                        length = 6,
                        modifier = Modifier.testTag("otp_code_input")
                    )

                    if (otpState.error != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = otpState.error ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // Verify Button
                    Button(
                        onClick = { viewModel.verifyOtp(otpState.code) },
                        enabled = otpState.code.length == 6 && authState !is AuthState.Loading,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("verify_otp_button")
                    ) {
                        if (authState is AuthState.Loading) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    text = if (currentLanguage == AppLanguage.AR) "تأكيد الرمز (Verify)" else "Verify OTP",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Resend OTP
                    if (otpState.resendTimer > 0) {
                        Text(
                            text = if (currentLanguage == AppLanguage.AR)
                                "إعادة إرسال الرمز بعد ${otpState.resendTimer} ثانية"
                            else
                                "Resend code in ${otpState.resendTimer}s",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.outline
                        )
                    } else {
                        Text(
                            text = if (currentLanguage == AppLanguage.AR) "إعادة إرسال الرمز (Resend Code)" else "Resend Code",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clickable {
                                    if (otpState.phone.isNotEmpty()) {
                                        viewModel.resendOtp(activity)
                                    }
                                }
                                .padding(8.dp)
                                .testTag("resend_otp_button")
                        )
                    }
                }

                if (authState is AuthState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .testTag("otp_loading_indicator")
                    )
                }
            }
        }
    }
}
