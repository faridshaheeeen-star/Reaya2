package com.example.ui.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.UserRole
import com.example.ui.components.ReayaButton
import com.example.ui.components.ReayaTopBar
import com.example.ui.components.RoleSelectionCard
import com.example.ui.theme.AppLanguage

@Composable
fun RoleSelectionScreen(
    selectedRole: UserRole,
    currentLanguage: AppLanguage,
    onRoleSelect: (UserRole) -> Unit,
    onToggleLanguage: () -> Unit,
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.testTag("role_selection_screen"),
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
                text = stringResource(id = R.string.choose_role_title),
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(id = R.string.choose_role_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Patient / Family Card
            RoleSelectionCard(
                role = UserRole.PATIENT_FAMILY,
                title = stringResource(id = R.string.role_patient_title),
                description = stringResource(id = R.string.role_patient_desc),
                icon = Icons.Filled.Person,
                isSelected = selectedRole == UserRole.PATIENT_FAMILY,
                onSelect = { onRoleSelect(UserRole.PATIENT_FAMILY) },
                testTag = "role_card_patient"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Nurse / Caregiver Card
            RoleSelectionCard(
                role = UserRole.NURSE_PROVIDER,
                title = stringResource(id = R.string.role_nurse_title),
                description = stringResource(id = R.string.role_nurse_desc),
                icon = Icons.Filled.MedicalServices,
                isSelected = selectedRole == UserRole.NURSE_PROVIDER,
                onSelect = { onRoleSelect(UserRole.NURSE_PROVIDER) },
                testTag = "role_card_nurse"
            )

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(32.dp))

            ReayaButton(
                text = stringResource(id = R.string.continue_action),
                onClick = onContinueClick,
                testTag = "role_continue_button"
            )
        }
    }
}
