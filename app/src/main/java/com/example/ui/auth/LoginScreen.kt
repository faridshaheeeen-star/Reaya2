package com.example.ui.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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
fun LoginScreen(
    state: LoginUiState,
    currentLanguage: AppLanguage,
    onPhoneChange: (String) -> Unit,
    onPassChange: (String) -> Unit,
    onToggleLanguage: () -> Unit,
    onBackClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onLoginSubmit: () -> Unit,
    onSignUpClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.testTag("login_screen"),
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
                text = stringResource(id = R.string.login),
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Phone Field
            ReayaTextField(
                value = state.phone,
                onValueChange = onPhoneChange,
                label = stringResource(id = R.string.phone_number),
                placeholder = stringResource(id = R.string.phone_placeholder),
                leadingIcon = Icons.Filled.Phone,
                isPhone = true,
                errorMessage = state.phoneError,
                testTag = "login_phone_input"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Password Field
            ReayaTextField(
                value = state.pass,
                onValueChange = onPassChange,
                label = stringResource(id = R.string.password),
                placeholder = stringResource(id = R.string.password_placeholder),
                leadingIcon = Icons.Filled.Lock,
                isPassword = true,
                errorMessage = state.passError,
                testTag = "login_password_input"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Forgot Password Link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = stringResource(id = R.string.forgot_password),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clickable { onForgotPasswordClick() }
                        .padding(4.dp)
                        .testTag("login_forgot_password_link")
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Submit Button
            ReayaButton(
                text = stringResource(id = R.string.login),
                onClick = onLoginSubmit,
                isLoading = state.isLoading,
                testTag = "login_submit_button"
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Don't have an account -> Sign Up
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (currentLanguage == AppLanguage.AR) "ليس لديك حساب؟ " else "Don't have an account? ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(id = R.string.register),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clickable { onSignUpClick() }
                        .padding(4.dp)
                        .testTag("login_signup_link")
                )
            }
        }
    }
}
