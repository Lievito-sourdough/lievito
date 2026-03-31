package com.lievito.app.feature_onboarding.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.lievito.app.feature_onboarding.presentation.viewmodels.LoginUiState
import com.lievito.app.feature_onboarding.presentation.viewmodels.LoginViewModel
import com.lievito.app.core.util.Preview
import com.lievito.app.feature_onboarding.presentation.components.BackAndNextButtons
import com.lievito.app.feature_onboarding.presentation.viewmodels.LoginUiEffect
import com.lievito.app.feature_onboarding.presentation.components.LabeledCredentialField
import com.lievito.app.feature_onboarding.presentation.components.OnboardingBottomActions
import com.lievito.app.feature_onboarding.presentation.components.OnboardingScreenLayout
import com.lievito.app.feature_onboarding.presentation.components.PlaceholderAvatar
import kotlinx.serialization.json.JsonNull.content


private class LoginUiStateProvider : PreviewParameterProvider<LoginUiState> {
    private val email = "example@example.com"
    private val password = "password"

    private val uiStates = listOf(
        LoginUiState(),
        LoginUiState(email, password),
        LoginUiState(email, password, true),
        LoginUiState(email, password, false, "Error message"),
        LoginUiState(email, password, false, null),
        LoginUiState(email, "", false, "No password entered")
    )

    override val values = uiStates.asSequence()
}

@PreviewLightDark
@Composable
private fun PreviewStates(
    @PreviewParameter(LoginUiStateProvider::class) uiState: LoginUiState
) {
    Preview {
        LoginScreenContent(
            uiState = uiState,
            onEmailChange = {},
            onPasswordChange = {},
            onNavigateToRegister = {},
            onNavigateToForgotPassword = {},
            onNavigateBack = {},
            onLogin = {})
    }

}

@Composable
fun LoginScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    // WithLifecycle pauses in background
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                LoginUiEffect.NavigateToHome -> onNavigateToHome()
                is LoginUiEffect.ShowSnackbar -> {/* Show snackbar //TODO: */
                }
            }
        }
    }

    LoginScreenContent(
        uiState = uiState,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onNavigateToRegister = onNavigateToRegister,
        onNavigateToForgotPassword = onNavigateToForgotPassword,
        onNavigateBack = onNavigateBack,
        onLogin = viewModel::login
    )
}


@Composable
private fun LoginScreenContent(
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    onNavigateBack: () -> Unit,
    onLogin: () -> Unit,
) {
    OnboardingScreenLayout(
        bottomBar = {
            OnboardingBottomActions(
                isLoading = uiState.isLoading,
                onNavigateBack = onNavigateBack,
                onNavigateNext = onLogin,
                backContent = { Text("Go back") },
                nextContent = {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_forward),
                        contentDescription = "Login",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.padding(2.dp))
                    Text("Login", maxLines = 1)
                }
            )
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start
        ) {
            Text(
                "Login",
                style = DisplayMediumEmphasized,
            )
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Login to your account.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.alignByBaseline()
                )
                TextButton(
                    onClick = onNavigateToRegister,
                    enabled = !uiState.isLoading,
                    modifier = Modifier.alignByBaseline()
                ) {
                    Text(
                        "Create account instead", style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        PlaceholderAvatar(
            Modifier, size = 150.dp
        )

        LabeledCredentialField(
            modifier = Modifier.padding(top = 8.dp),
            value = uiState.email,
            onValueChange = onEmailChange,
            label = { Text("Username or email:", style = MaterialTheme.typography.labelMedium) },
            placeholder = { Text("@username") },
            enabled = !uiState.isLoading
        )

        LabeledCredentialField(
            modifier = Modifier.padding(top = 8.dp),
            value = uiState.password,
            onValueChange = onPasswordChange,
            label = { Text("Password:", style = MaterialTheme.typography.labelMedium) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            enabled = !uiState.isLoading,
            isPassword = true
        )

        uiState.error?.let { error ->
            Text(
                text = error, color = Color.Red, modifier = Modifier.padding(top = 8.dp)
            )
        }
        TextButton(
            onClick = onNavigateToForgotPassword,
            enabled = !uiState.isLoading,
            modifier = Modifier
                .align(Alignment.Start)
                .padding(start = 12.dp)
        ) {
            Text(
                "Forgotten password?", style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
