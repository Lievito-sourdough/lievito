package com.lievito.app.core.presentation.navigation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.lievito.app.feature_onboarding.domain.usecase.SessionValidationResult
import com.lievito.app.feature_onboarding.domain.usecase.ValidateSessionUseCase
import com.lievito.app.core.presentation.home.HomeScreen
import com.lievito.app.feature_onboarding.presentation.screens.ForgotPasswordScreen
import com.lievito.app.feature_onboarding.presentation.screens.LoginScreen
import com.lievito.app.feature_onboarding.presentation.screens.RegisterCredentialsScreen
import com.lievito.app.feature_onboarding.presentation.screens.RegisterUsernameScreen
import com.lievito.app.feature_onboarding.presentation.screens.ResetPasswordScreen
import com.lievito.app.feature_onboarding.presentation.screens.WelcomeScreen
import com.lievito.app.feature_onboarding.presentation.viewmodels.RegisterViewModel
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.runBlocking

sealed class Screen(val route: String) {
    data object Welcome : Screen("welcome")
    data object Login : Screen("login")
    data object RegisterCredentials : Screen("register_credentials")
    data object RegisterUsername : Screen("register_username")
    data object ForgotPassword : Screen("forgot_password")
    data object ResetPassword : Screen("reset_password")
    data object Home : Screen("home")
    data object CompleteProfile : Screen("complete_profile")
}

private const val TAG = "LievitoNavHost"

@Composable
fun LievitoNavHost(
    supabaseClient: SupabaseClient,
    validateSessionUseCase: ValidateSessionUseCase,
    pendingDeepLink: String? = null,
    onDeepLinkHandled: (() -> Unit)? = null
) {
    val navController = rememberNavController()
    val registerViewModel: RegisterViewModel =
        hiltViewModel()

    // Determine if this is a password reset deep link BEFORE computing initial destination
    val isPasswordResetDeepLink = pendingDeepLink?.let {
        Log.d(TAG, "Checking deep link: $it")
        val isReset =
            it.contains("reset") || (it.contains("login-callback") && it.contains("type=recovery"))
        Log.d(TAG, "Is password reset deep link: $isReset")
        isReset
    } ?: false

    var isPasswordResetFlow by remember { mutableStateOf(isPasswordResetDeepLink) }

    val initialDestination = runBlocking {
        Log.d(TAG, "Determining initial destination, pendingDeepLink: $pendingDeepLink")

        // Could be lievito://reset-callback or lievito://login-callback?type=recovery
        if (isPasswordResetDeepLink) {
            Log.d(TAG, "Password reset deep link detected, returning reset_password route")
            return@runBlocking Screen.ResetPassword.route
        }

        val session = supabaseClient.auth.currentSessionOrNull()
        Log.d(TAG, "Current session: ${session?.user?.id}")

        if (session != null) {
            // Check if profile is complete
            try {
                val profile = supabaseClient.postgrest["profiles"]
                    .select()
                    .decodeList<ProfileResponse>()
                    .find { it.user_id == session.user?.id }

                if (profile == null || profile.username.isEmpty() || profile.display_name.isEmpty()) {
                    Log.d(TAG, "Profile incomplete, redirecting to complete profile")
                    Screen.CompleteProfile.route
                } else {
                    Log.d(TAG, "Profile complete, going to home")
                    Screen.Home.route
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to check profile: ${e.message}")
                Screen.CompleteProfile.route
            }
        } else {
            Screen.Welcome.route
        }
    }

    // Check the session is valid, and handle changes if needed
    LaunchedEffect(Unit) {
        supabaseClient.auth.sessionStatus.collectLatest { status ->
            // Get the current value of isPasswordResetFlow at each emission
            val currentIsPasswordResetFlow = isPasswordResetFlow
            handleSessionChange(
                status = status,
                validateSessionUseCase = validateSessionUseCase,
                supabaseClient = supabaseClient,
                navController = navController,
                isPasswordResetFlow = currentIsPasswordResetFlow
            )
        }
    }


    NavHost(
        navController = navController,
        startDestination = initialDestination
    ) {
        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                onNavigateToRegister = { navController.navigate(Screen.RegisterCredentials.route)}
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Screen.RegisterCredentials.route) },
                onNavigateToForgotPassword = { navController.navigate(Screen.ForgotPassword.route) },
                onNavigateBack = { navController.navigate(Screen.Welcome.route) }
            )
        }

        composable(Screen.RegisterCredentials.route) {
            RegisterCredentialsScreen(
                viewModel = registerViewModel,
                onNavigateToUsername = {
                    navController.navigate(Screen.RegisterUsername.route) {
                        popUpTo(Screen.RegisterCredentials.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.RegisterUsername.route) {
            RegisterUsernameScreen(
                viewModel = registerViewModel,
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // For completing profile after email confirmation or on app start
        composable(Screen.CompleteProfile.route) {
            RegisterUsernameScreen(
                viewModel = registerViewModel,
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(
                onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.ResetPassword.route) {
            ResetPasswordScreen(
                onNavigateToHome = {
                    isPasswordResetFlow = false
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToWelcome = { navController.navigate(Screen.Welcome) }
            )
        }
    }
}

/**
 * Handle session changes - navigate to appropriate screen based on auth state
 */
private suspend fun handleSessionChange(
    status: SessionStatus,
    validateSessionUseCase: ValidateSessionUseCase,
    supabaseClient: SupabaseClient,
    navController: NavHostController,
    isPasswordResetFlow: Boolean = false
) {
    when (status) {
        is SessionStatus.Authenticated -> {
            // Skip navigation if we're in password reset flow
            if (isPasswordResetFlow) {
                Log.d(TAG, "In password reset flow, skipping session change navigation")
                return
            }

            val currentRoute = navController.currentDestination?.route
            Log.d(TAG, "Session authenticated, current route: $currentRoute")

            // User is logged in, check if profile is complete
            val session = supabaseClient.auth.currentSessionOrNull()
            val userId = session?.user?.id

            if (userId != null) {
                try {
                    val profile = supabaseClient.postgrest["profiles"]
                        .select()
                        .decodeList<ProfileResponse>()
                        .find { it.user_id == userId }

                    val isProfileComplete = profile != null &&
                            profile.username.isNotEmpty() &&
                            profile.display_name.isNotEmpty()

                    when {
                        !isProfileComplete && !isCurrentDestination(
                            navController,
                            Screen.CompleteProfile.route
                        ) -> {
                            Log.d(TAG, "Profile incomplete, navigating to complete profile")
                            navController.navigate(Screen.CompleteProfile.route) {
                                popUpTo(Screen.Home.route) { inclusive = true }
                            }
                        }

                        isProfileComplete && !isCurrentDestination(
                            navController,
                            Screen.Home.route
                        ) -> {
                            Log.d(TAG, "Profile complete, navigating to home")
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Welcome.route) { inclusive = true }
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to check profile: ${e.message}")
                    if (!isCurrentDestination(navController, Screen.CompleteProfile.route)) {
                        navController.navigate(Screen.CompleteProfile.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    }
                }
            }
        }

        is SessionStatus.NotAuthenticated -> {
            if (status.isSignOut) {
                if (!isCurrentDestination(navController, Screen.Welcome.route)) {
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            } else {
                val isValid = validateSessionWithServer(validateSessionUseCase)
                if (!isValid && !isCurrentDestination(navController, Screen.Welcome.route)) {
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            }
        }

        is SessionStatus.RefreshFailure -> {
            try {
                supabaseClient.auth.signOut()
            } catch (_: Exception) {
            }
            if (!isCurrentDestination(navController, Screen.Welcome.route)) {
                navController.navigate(Screen.Welcome.route) {
                    popUpTo(Screen.Home.route) { inclusive = true }
                }
            }
        }

        else -> { /* No change, no handling needed*/
        }
    }
}

private suspend fun validateSessionWithServer(validateSessionUseCase: ValidateSessionUseCase): Boolean {
    return try {
        val result = validateSessionUseCase.validate()
        result is SessionValidationResult.Valid
    } catch (e: Exception) {
        false
    }
}

private fun isCurrentDestination(navController: NavHostController, route: String): Boolean {
    return navController.currentDestination?.route == route
}

@kotlinx.serialization.Serializable
private data class ProfileResponse(
    val user_id: String,
    val username: String,
    val display_name: String
)
