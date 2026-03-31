package com.lievito.app.feature_onboarding.presentation.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lievito.app.R
import com.lievito.app.core.presentation.theme.DisplayMediumEmphasized
import com.lievito.app.feature_onboarding.presentation.components.LabeledCredentialField
import com.lievito.app.feature_onboarding.presentation.components.OnboardingBottomActions
import com.lievito.app.feature_onboarding.presentation.components.OnboardingScreenLayout
import com.lievito.app.feature_onboarding.presentation.viewmodels.ResetPasswordUiEffect
import com.lievito.app.feature_onboarding.presentation.viewmodels.ResetPasswordViewModel

@Composable
fun ResetPasswordScreen(
    onNavigateToHome: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: ResetPasswordViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ResetPasswordUiEffect.NavigateToHome -> onNavigateToHome()
                is ResetPasswordUiEffect.ShowSnackbar -> { /* Show snackbar //TODO: */
                }
            }
        }
    }

    ResetPasswordScreenContent(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onResetPassword = viewModel::resetPassword,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange
    )
}

@Composable
private fun ResetPasswordScreenContent(
    uiState: com.lievito.app.feature_onboarding.presentation.viewmodels.ResetPasswordUiState,
    onNavigateBack: () -> Unit,
    onResetPassword: () -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit
) {
    OnboardingScreenLayout(
        bottomBar = {
            OnboardingBottomActions(
                isLoading = uiState.isLoading,
                onNavigateBack = onNavigateBack,
                onNavigateNext = onResetPassword,
                modifier = Modifier.padding(top = 24.dp),
                backContent = { Text("Go back") },
                nextContent = {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_forward),
                        contentDescription = "Reset password",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                    Text("Reset")
                }
            )
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                "Reset password",
                style = DisplayMediumEmphasized,
            )
            Text(
                "Enter your new password below",
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        LabeledCredentialField(
            modifier = Modifier.padding(top = 24.dp),
            value = uiState.password,
            onValueChange = onPasswordChange,
            label = { Text("New password:", style = MaterialTheme.typography.labelMedium) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            enabled = !uiState.isLoading,
            isPassword = true
        )

        LabeledCredentialField(
            modifier = Modifier.padding(top = 16.dp),
            value = uiState.confirmPassword,
            onValueChange = onConfirmPasswordChange,
            label = { Text("Confirm password:", style = MaterialTheme.typography.labelMedium) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            enabled = !uiState.isLoading,
            isPassword = true
        )

        uiState.error?.let { error ->
            Text(
                text = error,
                color = Color.Red,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(Modifier.weight(1f, fill = false))
    }
}
