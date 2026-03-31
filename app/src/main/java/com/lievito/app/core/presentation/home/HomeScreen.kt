package com.lievito.app.core.presentation.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.lievito.app.feature_onboarding.presentation.viewmodels.LoginUiEffect
import com.lievito.app.feature_onboarding.presentation.viewmodels.LogoutUiEffect
import com.lievito.app.feature_onboarding.presentation.viewmodels.LogoutViewModel

@Composable
fun HomeScreen(
    viewModel: LogoutViewModel = hiltViewModel(),
    onNavigateToWelcome: () -> Unit
) {
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                LogoutUiEffect.NavigateToWelcome -> onNavigateToWelcome()
                is LogoutUiEffect.ShowSnackbar -> {/* Show snackbar //TODO: */
                }
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text("Home")
        Button(
            onClick = viewModel::logout,
            content = { Text("Sign out") }
        )
    }
}