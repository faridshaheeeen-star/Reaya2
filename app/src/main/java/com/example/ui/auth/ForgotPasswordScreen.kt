package com.example.ui.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.ReayaButton
import com.example.ui.components.ReayaTextField
import com.example.ui.components.ReayaTopBar
import com.example.ui.theme.AppLanguage

@Composable
fun ForgotPasswordScreen(
    currentLanguage: AppLanguage,
    onToggleLanguage: () -> Unit,
    onBackClick: () -> Unit,
    onSubmitReset: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var phone by remember { mutableStateOf("") }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.testTag("forgot_password_screen"),
        topBar = {
            ReayaTopBar(
                onBackClick = onBackClick,
                currentLanguage = currentLanguage,
                onToggleLanguage = onToggleLanguage
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text(
                text = stringResource(id = R.string.forgot_password),
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (currentLanguage == AppLanguage.AR)
                    "أدخل رقم هاتفك المحمول المصري المسجل وسنرسل لك رمز إعادة ضبط كلمة المرور"
                else
                    "Enter your registered Egyptian mobile number to receive a password reset verification code.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            ReayaTextField(
                value = phone,
                onValueChange = {
                    phone = it
                    phoneError = null
                },
                label = stringResource(id = R.string.phone_number),
                placeholder = stringResource(id = R.string.phone_placeholder),
                leadingIcon = Icons.Filled.Phone,
                isPhone = true,
                errorMessage = phoneError,
                testTag = "forgot_phone_input"
            )

            Spacer(modifier = Modifier.height(32.dp))

            ReayaButton(
                text = stringResource(id = R.string.reset_password),
                onClick = {
                    if (phone.length < 10) {
                        phoneError = if (currentLanguage == AppLanguage.AR) "رقم الهاتف غير صحيح" else "Invalid phone number"
                    } else {
                        onSubmitReset(phone)
                    }
                },
                isLoading = isLoading,
                testTag = "forgot_submit_button"
            )
        }
    }
}
