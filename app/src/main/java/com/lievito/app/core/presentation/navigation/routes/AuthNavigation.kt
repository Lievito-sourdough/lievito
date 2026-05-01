package com.lievito.app.core.presentation.navigation.routes

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.lievito.app.core.presentation.navigation.Screen
import com.lievito.app.core.presentation.navigation.extensions.popUpToFeed
import com.lievito.app.core.presentation.navigation.extensions.popUpToWelcome
import com.lievito.app.feature_onboarding.presentation.screens.AboutYouScreen
import com.lievito.app.feature_onboarding.presentation.screens.ForgotPasswordScreen
import com.lievito.app.feature_onboarding.presentation.screens.LoginScreen
import com.lievito.app.feature_onboarding.presentation.screens.PreferencesScreen
import com.lievito.app.feature_onboarding.presentation.screens.RegisterCredentialsScreen
import com.lievito.app.feature_onboarding.presentation.screens.RegisterUsernameScreen
import com.lievito.app.feature_onboarding.presentation.screens.ResetPasswordScreen
import com.lievito.app.feature_onboarding.presentation.screens.WelcomeScreen

fun NavGraphBuilder.authNavigation(navController: NavHostController) {
    composable(Screen.Auth.WELCOME) {
        WelcomeScreen(
            onNavigateToLogin = { navController.navigate(Screen.Auth.LOGIN) },
            onNavigateToAbout = { navController.navigate(Screen.Auth.ABOUTYOU) }
        )
    }

    composable(Screen.Auth.ABOUTYOU) {
        AboutYouScreen(
            onNavigateToWelcomeScreen = { navController.navigate(Screen.Auth.WELCOME) },
            onNavigateToPreferences = { navController.navigate(Screen.Auth.PREFERENCES) }
        )
    }

    composable(Screen.Auth.PREFERENCES) {
        PreferencesScreen(
            onNavigateToAboutYouScreen = { navController.navigate(Screen.Auth.ABOUTYOU) },
            onNavigateToRegister = { navController.navigate(Screen.Auth.REGISTERCREDENTIALS) }
        )
    }

    composable(Screen.Auth.LOGIN) {
        LoginScreen(
            onNavigateToHome = { /* Let AuthSessionManager handle navigation */ },
            onNavigateToRegister = { navController.navigate(Screen.Auth.REGISTERCREDENTIALS) },
            onNavigateToForgotPassword = { navController.navigate(Screen.Auth.FORGOTPASSWORD) },
            onNavigateBack = { navController.navigate(Screen.Auth.WELCOME) }
        )
    }

    composable(Screen.Auth.REGISTERCREDENTIALS) {
        RegisterCredentialsScreen(
            viewModel = hiltViewModel(),
            onNavigateToUsername = {
                navController.navigate(Screen.Auth.REGISTERUSERNAME) {
                    popUpTo(Screen.Auth.REGISTERCREDENTIALS) { inclusive = true }
                }
            },
            onNavigateToLogin = { navController.navigate(Screen.Auth.LOGIN) },
            onNavigateBack = { navController.popBackStack() }
        )
    }

    composable(Screen.Auth.REGISTERUSERNAME) {
        RegisterUsernameScreen(
            viewModel = hiltViewModel(),
            onNavigateToHome = { navController.navigate(Screen.Starter.OVERVIEW) },
            onNavigateToLogin = { navController.navigate(Screen.Auth.LOGIN) },
            onNavigateBack = { navController.popBackStack() }
        )
    }

    composable(Screen.Auth.COMPLETEPROFILE) {
        RegisterUsernameScreen(
            viewModel = hiltViewModel(),
            onNavigateToHome = { navController.navigate(Screen.Starter.OVERVIEW) },
            onNavigateToLogin = { navController.navigate(Screen.Auth.LOGIN) },
            onNavigateBack = { navController.popBackStack() }
        )
    }

    composable(Screen.Auth.FORGOTPASSWORD) {
        ForgotPasswordScreen(
            onNavigateToLogin = { navController.navigate(Screen.Auth.LOGIN) },
            onNavigateBack = { navController.popBackStack() }
        )
    }

    composable(Screen.Auth.RESETPASSWORD) {
        ResetPasswordScreen(
            onNavigateToHome = { navController.popUpToWelcome() },
            onNavigateBack = { navController.popBackStack() }
        )
    }
}
