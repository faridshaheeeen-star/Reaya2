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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import com.example.data.model.UserRole
import com.example.ui.components.EgyptianGovernorateDropdown
import com.example.ui.components.ReayaButton
import com.example.ui.components.ReayaTextField
import com.example.ui.components.ReayaTopBar
import com.example.ui.theme.AppLanguage

@Composable
fun RegisterScreen(
    state: RegisterUiState,
    role: UserRole,
    currentLanguage: AppLanguage,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onGovernorateChange: (String) -> Unit,
    onSyndicateChange: (String) -> Unit,
    onPassChange: (String) -> Unit,
    onTermsChange: (Boolean) -> Unit,
    onToggleLanguage: () -> Unit,
    onBackClick: () -> Unit,
    onRegisterSubmit: () -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.testTag("register_screen"),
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
                text = stringResource(id = R.string.register),
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Role Badge text
            val roleText = if (role == UserRole.NURSE_PROVIDER) {
                if (currentLanguage == AppLanguage.AR) "حساب ممرض / ممرضة معتمد" else "Registered Nurse Account"
            } else {
                if (currentLanguage == AppLanguage.AR) "حساب مريض / أسرة" else "Patient / Family Account"
            }
            Text(
                text = roleText,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Full Name Input
            ReayaTextField(
                value = state.fullName,
                onValueChange = onNameChange,
                label = stringResource(id = R.string.full_name),
                placeholder = stringResource(id = R.string.full_name_placeholder),
                leadingIcon = Icons.Filled.Person,
                errorMessage = state.nameError,
                testTag = "register_name_input"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Phone Input
            ReayaTextField(
                value = state.phone,
                onValueChange = onPhoneChange,
                label = stringResource(id = R.string.phone_number),
                placeholder = stringResource(id = R.string.phone_placeholder),
                leadingIcon = Icons.Filled.Phone,
                isPhone = true,
                errorMessage = state.phoneError,
                testTag = "register_phone_input"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Governorate Dropdown
            EgyptianGovernorateDropdown(
                selectedGovernorate = state.governorate,
                onGovernorateSelected = onGovernorateChange,
                label = stringResource(id = R.string.governorate),
                testTag = "register_governorate_dropdown"
            )

            // Syndicate ID Input for Nurses
            if (role == UserRole.NURSE_PROVIDER) {
                Spacer(modifier = Modifier.height(16.dp))
                ReayaTextField(
                    value = state.syndicateId,
                    onValueChange = onSyndicateChange,
                    label = stringResource(id = R.string.syndicate_id),
                    placeholder = stringResource(id = R.string.syndicate_id_placeholder),
                    leadingIcon = Icons.Filled.Badge,
                    errorMessage = state.syndicateError,
                    testTag = "register_syndicate_input"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Password Input
            ReayaTextField(
                value = state.pass,
                onValueChange = onPassChange,
                label = stringResource(id = R.string.password),
                placeholder = stringResource(id = R.string.password_placeholder),
                leadingIcon = Icons.Filled.Lock,
                isPassword = true,
                errorMessage = state.passError,
                testTag = "register_password_input"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Terms & Conditions Checkbox
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = state.agreedToTerms,
                    onCheckedChange = onTermsChange,
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("register_terms_checkbox")
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(id = R.string.agree_terms),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .clickable { onTermsChange(!state.agreedToTerms) }
                )
            }
            if (state.termsError != null) {
                Text(
                    text = state.termsError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 12.dp, top = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Submit Button
            ReayaButton(
                text = stringResource(id = R.string.register),
                onClick = onRegisterSubmit,
                isLoading = state.isLoading,
                testTag = "register_submit_button"
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Already have account link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (currentLanguage == AppLanguage.AR) "لديك حساب بالفعل؟ " else "Already have an account? ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(id = R.string.login),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clickable { onLoginClick() }
                        .padding(4.dp)
                        .testTag("register_login_link")
                )
            }
        }
    }
}
