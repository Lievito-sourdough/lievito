package com.lievito.app.feature_onboarding.presentation.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lievito.app.R
import com.lievito.app.core.presentation.theme.DisplayMediumEmphasized
import com.lievito.app.core.util.Preview
import com.lievito.app.feature_onboarding.presentation.components.LabeledCredentialField
import com.lievito.app.feature_onboarding.presentation.components.OnboardingBottomActions
import com.lievito.app.feature_onboarding.presentation.components.OnboardingScreenLayout
import com.lievito.app.feature_onboarding.presentation.viewmodels.RegisterUiEffect
import com.lievito.app.feature_onboarding.presentation.viewmodels.RegisterUiState
import com.lievito.app.feature_onboarding.presentation.viewmodels.RegisterViewModel

private class RegisterCredentialsUiStateProvider : PreviewParameterProvider<RegisterUiState> {
    private val uiStates = listOf(
        RegisterUiState(),
        RegisterUiState(
            email = "test@example.com",
            password = "password",
            confirmPassword = "password",
            isLoading = true,
            error = null,
            isEmailConfirmationPending = true,
        )
    )
    override val values = uiStates.asSequence()
}

@PreviewLightDark
@Composable
private fun PreviewStates(
    @PreviewParameter(RegisterCredentialsUiStateProvider::class) uiState: RegisterUiState
) {
    Preview {
        RegisterCredentialsScreenContent(
            uiState = uiState,
            onNavigateToLogin = {},
            onNavigateToUsername = {},
            onNavigateBack = {},
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            clearConfirmationPending = {},
            onRegister = {}
        )
    }
}

@Composable
fun RegisterCredentialsScreen(
    onNavigateToUsername: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                RegisterUiEffect.NavigateToHome -> { /* Not used here */ }
                RegisterUiEffect.NavigateToUsername -> onNavigateToUsername()
                is RegisterUiEffect.ShowSnackbar -> { /* Show snackbar //TODO: */
                }
            }
        }
    }

    RegisterCredentialsScreenContent(
        uiState = uiState,
        onNavigateToUsername = onNavigateToUsername,
        onNavigateToLogin = onNavigateToLogin,
        onNavigateBack = onNavigateBack,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        clearConfirmationPending = viewModel::clearConfirmationPending,
        onRegister = viewModel::register
    )
}

@Composable
private fun RegisterCredentialsScreenContent(
    uiState: RegisterUiState,
    onNavigateToLogin: () -> Unit,
    onNavigateToUsername: () -> Unit,
    onNavigateBack: () -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    clearConfirmationPending: () -> Unit,
    onRegister: () -> Unit
) {
    OnboardingScreenLayout(
        bottomBar = {
            OnboardingBottomActions(
                isLoading = uiState.isLoading,
                onNavigateBack = onNavigateBack,
                onNavigateNext = onRegister,
                modifier = Modifier.padding(top = 24.dp),
                backContent = { Text("Go back") },
                nextContent = {
                    Icon(
                        painter =  painterResource(R.drawable.ic_arrow_forward),
                        contentDescription = "Register",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                    Text("Register")
                }
            )
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                "Create account",
                style = DisplayMediumEmphasized,
            )
            Text(
                "Enter your email and password to complete registration",
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        LabeledCredentialField(
            modifier = Modifier.padding(top = 24.dp),
            value = uiState.email,
            onValueChange = onEmailChange,
            label = { Text("Email", style = MaterialTheme.typography.labelMedium) },
            placeholder = { Text("user@example.org") },
            enabled = !uiState.isLoading,
        )

        LabeledCredentialField(
            modifier = Modifier.padding(top = 16.dp),
            value = uiState.password,
            onValueChange = onPasswordChange,
            label = { Text("Password:", style = MaterialTheme.typography.labelMedium) },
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

        if (uiState.isEmailConfirmationPending) {
            Text(
                text = "Check your email and click the confirmation link to activate your account",
                color = Color(0xFF4CAF50),
                modifier = Modifier.padding(top = 16.dp)
            )
        } else {
            TextButton(
                onClick = onNavigateToLogin,
                enabled = !uiState.isLoading,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(
                    "Login instead", style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
