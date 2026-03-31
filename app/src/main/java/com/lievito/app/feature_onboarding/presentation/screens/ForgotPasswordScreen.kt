package com.lievito.app.feature_onboarding.presentation.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.lievito.app.feature_onboarding.presentation.viewmodels.ForgotPasswordUiEffect
import com.lievito.app.feature_onboarding.presentation.viewmodels.ForgotPasswordUiState
import com.lievito.app.feature_onboarding.presentation.viewmodels.ForgotPasswordViewModel

private class ForgotPasswordUiStateProvider : PreviewParameterProvider<ForgotPasswordUiState> {
    private val uiStates = listOf(
        ForgotPasswordUiState(),
        ForgotPasswordUiState(email = "test@example.com"),
        ForgotPasswordUiState(email = "test@example.com", isLoading = true),
        ForgotPasswordUiState(email = "test@example.com", isEmailSent = true),
        ForgotPasswordUiState(email = "", error = "Email is required")
    )
    override val values = uiStates.asSequence()
}

@PreviewLightDark
@Composable
private fun PreviewStates(
    @PreviewParameter(ForgotPasswordUiStateProvider::class) uiState: ForgotPasswordUiState
) {
    Preview {
        ForgotPasswordScreenContent(
            uiState = uiState,
            onNavigateToLogin = {},
            onNavigateBack = {},
            onSendResetEmail = {},
            onEmailChange = {}
        )
    }
}

@Composable
fun ForgotPasswordScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: ForgotPasswordViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ForgotPasswordUiEffect.NavigateBack -> onNavigateBack()
                is ForgotPasswordUiEffect.ShowSnackbar -> { /* Show snackbar //TODO: */
                }
            }
        }
    }

    ForgotPasswordScreenContent(
        uiState = uiState,
        onNavigateToLogin = onNavigateToLogin,
        onNavigateBack = onNavigateBack,
        onSendResetEmail = viewModel::sendResetEmail,
        onEmailChange = viewModel::onEmailChange
    )
}

@Composable
private fun ForgotPasswordScreenContent(
    uiState: ForgotPasswordUiState,
    onNavigateToLogin: () -> Unit,
    onNavigateBack: () -> Unit,
    onSendResetEmail: () -> Unit,
    onEmailChange: (String) -> Unit
) {
    OnboardingScreenLayout(
        bottomBar = {
            OnboardingBottomActions(
                isLoading = uiState.isLoading,
                onNavigateBack = onNavigateBack,
                onNavigateNext = onSendResetEmail,
                backContent = { Text("Go back") },
                nextContent = {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_forward),
                        contentDescription = "Send reset email",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                    Text("Send")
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
                "Enter your email address and we'll send you a link to reset your password",
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        LabeledCredentialField(
            modifier = Modifier.padding(top = 24.dp),
            value = uiState.email,
            onValueChange = onEmailChange,
            label = { Text("Email:", style = MaterialTheme.typography.labelMedium) },
            placeholder = { Text("user@example.org") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            enabled = !uiState.isLoading && !uiState.isEmailSent,
            isError = uiState.error != null
        )

        // TODO: Error text instead of raw errors
        uiState.error?.let { error ->
            Text(
                text = error,
                color = Color.Red,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (uiState.isEmailSent) {
            Text(
                text = "Password reset email sent! Check your inbox.",
                color = Color(0xFF4CAF50),
                modifier = Modifier.padding(top = 16.dp)
            )
            Button(
                onClick = onNavigateBack,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text("Back to login")
            }
        }

        Spacer(Modifier.weight(1f, fill = false))
    }
}
