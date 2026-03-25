package com.lievito.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.lievito.app.domain.usecase.SessionValidationResult
import com.lievito.app.domain.usecase.ValidateSessionUseCase
import com.lievito.app.ui.screens.home.HomeScreen
import com.lievito.app.ui.screens.onboarding.ForgotPasswordScreen
import com.lievito.app.ui.screens.onboarding.LoginScreen
import com.lievito.app.ui.screens.onboarding.RegisterScreen
import com.lievito.app.ui.screens.onboarding.WelcomeScreen
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.runBlocking

sealed class Screen(val route: String) {
    data object Welcome : Screen("welcome")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object ForgotPassword : Screen("forgot_password")
    data object Home : Screen("home")
}

@Composable
fun LievitoNavHost(
    supabaseClient: SupabaseClient,
    validateSessionUseCase: ValidateSessionUseCase
) {
    val navController = rememberNavController()

    // Send to home if logged in
    val initialDestination = runBlocking {
        if (supabaseClient.auth.currentSessionOrNull() != null) {
            Screen.Home.route
        } else {
            Screen.Welcome.route
        }
    }
    
    // Check the session is valid, and handle changes if needed
    LaunchedEffect(Unit) {
        supabaseClient.auth.sessionStatus.collectLatest { status ->
            handleSessionChange(
                status = status,
                validateSessionUseCase = validateSessionUseCase,
                supabaseClient = supabaseClient,
                navController = navController
            )
        }
    }
    
    NavHost(
        navController = navController,
        startDestination = initialDestination
    ) {
        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onNavigateToLogin = { navController.navigate(Screen.Login.route) }
            )
        }
        
        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onNavigateToForgotPassword = { navController.navigate(Screen.ForgotPassword.route) }
            )
        }
        
        composable(Screen.Register.route) {
            RegisterScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(Screen.Home.route) {
            HomeScreen()
        }
    }
}

/**
 * Handle session changes - navigate to appropriate screen based on auth state
 *
 * @param status The current session status
 */
private suspend fun handleSessionChange(
    status: SessionStatus,
    validateSessionUseCase: ValidateSessionUseCase,
    supabaseClient: SupabaseClient,
    navController: NavHostController
) {
    when (status) {
        is SessionStatus.Authenticated -> {
            // User is logged in, navigate to home
            if (!isCurrentDestination(navController, Screen.Home.route)) {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Welcome.route) { inclusive = true }
                }
            }
        }
        
        is SessionStatus.NotAuthenticated -> {
            if (status.isSignOut) {
                // User explicitly signed out, go to welcome
                if (!isCurrentDestination(navController, Screen.Welcome.route)) {
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            } else {
                // Session was invalidated (not by explicitly signing out), check with server
                val isValid = validateSessionWithServer(validateSessionUseCase)
                if (!isValid && !isCurrentDestination(navController, Screen.Welcome.route)) {
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            }
        }
        
        is SessionStatus.RefreshFailure -> {
            // Failed to refresh session, sign out locally and navigate to welcome
            try { supabaseClient.auth.signOut() } catch (_: Exception) {}
            if (!isCurrentDestination(navController, Screen.Welcome.route)) {
                navController.navigate(Screen.Welcome.route) {
                    popUpTo(Screen.Home.route) { inclusive = true }
                }
            }
        }
        
        else -> { /* No change, no handling needed*/ }
    }
}

/**
 * Validate the current session with the server
 *
 * @param validateSessionUseCase The use case to validate the session
 */
private suspend fun validateSessionWithServer(validateSessionUseCase: ValidateSessionUseCase): Boolean {
    return try {
        val result = validateSessionUseCase.validate()
        result is SessionValidationResult.Valid
    } catch (e: Exception) {
        false
    }
}

/**
 * Check if the current destination is the same as the given route
 *
 * @param navController The navigation controller
 */
private fun isCurrentDestination(navController: NavHostController, route: String): Boolean {
    return navController.currentDestination?.route == route
}