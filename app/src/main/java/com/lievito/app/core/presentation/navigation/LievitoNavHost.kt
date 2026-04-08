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
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.lievito.app.BuildConfig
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
import com.lievito.app.feature_imagepicker.presentation.components.rememberCameraLauncher
import com.lievito.app.feature_imagepicker.presentation.components.rememberGalleryLauncher
import com.lievito.app.core.debug.presentation.screens.CreateRecipeScreen
import com.lievito.app.core.debug.presentation.screens.CreateRecipeViewModel
import com.lievito.app.core.debug.presentation.screens.DebugMenuScreen
import com.lievito.app.core.debug.presentation.screens.ImagePickerTestScreen
import com.lievito.app.core.debug.presentation.screens.RecipeDetailScreen
import com.lievito.app.core.debug.presentation.screens.RecipeDetailViewModel
import com.lievito.app.core.debug.presentation.screens.RecipeTestScreen
import com.lievito.app.core.debug.presentation.screens.RecipeTestViewModel
import com.lievito.app.feature_preferences.presentation.screen.DebugPreferenceScreen
import com.lievito.app.feature_onboarding.presentation.screens.AboutYouScreen
import com.lievito.app.feature_onboarding.presentation.screens.PreferencesScreen
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.runBlocking

sealed class Screen(val route: String) {
    data object Welcome : Screen("welcome")
    data object AboutYou : Screen("about_you")
    data object Preferences : Screen("preferences")
    data object Login : Screen("login")
    data object RegisterCredentials : Screen("register_credentials")
    data object RegisterUsername : Screen("register_username")
    data object ForgotPassword : Screen("forgot_password")
    data object ResetPassword : Screen("reset_password")
    data object Home : Screen("home")
    data object CompleteProfile : Screen("complete_profile")
    data object DebugMenu : Screen("debug_menu")
    data object ImagePickerTest : Screen("image_picker_test")
    data object DebugPreference : Screen("debug_preference")
    data object RecipeTest : Screen("recipe_test")
    data object CreateRecipe : Screen("create_recipe")
    data object RecipeDetail : Screen("recipe_detail/{recipeId}") {
        fun createRoute(recipeId: String) = "recipe_detail/$recipeId"
    }
}

private const val TAG = "LievitoNavHost"

@Composable
fun LievitoNavHost(
    navController: NavHostController,
    supabaseClient: SupabaseClient,
    validateSessionUseCase: ValidateSessionUseCase,
    pendingDeepLink: String? = null,
    onDeepLinkHandled: (() -> Unit)? = null,
) {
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
        var isFirstEmission = true
        supabaseClient.auth.sessionStatus.collectLatest { status ->
            // Skip navigation on first emission to avoid navigating away from debug screens
            if (isFirstEmission) {
                isFirstEmission = false
                return@collectLatest
            }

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
                onNavigateToAbout = { navController.navigate(Screen.AboutYou.route)}
            )
        }

        composable(Screen.AboutYou.route) {
            AboutYouScreen(
                onNavigateToWelcomeScreen = { navController.navigate(Screen.Welcome.route)},
                onNavigateToPreferences = {navController.navigate(Screen.Preferences.route)}
            )
        }

        composable(Screen.Preferences.route) {
            PreferencesScreen(
                onNavigateToAboutYouScreen = {navController.navigate(Screen.AboutYou.route)},
                onNavigateToRegister = {navController.navigate(Screen.RegisterCredentials.route)}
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

        if (BuildConfig.DEBUG) {
            composable(Screen.ImagePickerTest.route) {
                val cameraState = rememberCameraLauncher()
                val galleryState = rememberGalleryLauncher()
                ImagePickerTestScreen(
                    onNavigateBack = { navController.popBackStack() },
                    cameraState = cameraState,
                    galleryState = galleryState
                )
            }

            composable(Screen.DebugMenu.route) {
                DebugMenuScreen(
                    onNavigateToImagePickerTest = { navController.navigate(Screen.ImagePickerTest.route) },
                    onNavigateToDebugPreference = { navController.navigate(Screen.DebugPreference.route) },
                    onNavigateToRecipeTest = { navController.navigate(Screen.RecipeTest.route) },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.DebugPreference.route) {
                DebugPreferenceScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.RecipeTest.route) {
                val viewModel: RecipeTestViewModel = hiltViewModel()
                val cameraState = rememberCameraLauncher()
                val galleryState = rememberGalleryLauncher()
                RecipeTestScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToCreateRecipe = { navController.navigate(Screen.CreateRecipe.route) },
                    onNavigateToRecipeDetail = { recipeId ->
                        navController.navigate(Screen.RecipeDetail.createRoute(recipeId))
                    },
                    getRecipesUseCase = viewModel.useCases.getRecipesUseCase,
                    createRecipeUseCase = viewModel.useCases.createRecipeUseCase,
                    deleteRecipeUseCase = viewModel.useCases.deleteRecipeUseCase,
                    getTagsUseCase = viewModel.useCases.getTagsUseCase,
                    cameraState = cameraState,
                    galleryState = galleryState
                )
            }

            composable(
                route = Screen.RecipeDetail.route,
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
            ) { backStackEntry ->
                val recipeId = backStackEntry.arguments?.getString("recipeId") ?: return@composable
                val viewModel: RecipeDetailViewModel = hiltViewModel()
                RecipeDetailScreen(
                    recipeId = recipeId,
                    onNavigateBack = { navController.popBackStack() },
                    getRecipeDetailUseCase = viewModel.getRecipeDetailUseCase
                )
            }

            composable(Screen.CreateRecipe.route) {
                val createViewModel: CreateRecipeViewModel = hiltViewModel()
                val cameraState = rememberCameraLauncher()
                val galleryState = rememberGalleryLauncher()
                CreateRecipeScreen(
                    onNavigateBack = { navController.popBackStack() },
                    createRecipeUseCase = createViewModel.createRecipeUseCase,
                    getTagsUseCase = createViewModel.getTagsUseCase,
                    uploadImageUseCase = createViewModel.uploadImageUseCase,
                    currentUser = createViewModel.currentUser,
                    cameraState = cameraState,
                    galleryState = galleryState
                )
            }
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
    val debugRoutes = setOf(Screen.DebugMenu.route, Screen.ImagePickerTest.route, Screen.RecipeTest.route)

    when (status) {
        is SessionStatus.Authenticated -> {
            // Skip navigation if we're in password reset flow or on debug screens
            if (isPasswordResetFlow) {
                Log.d(TAG, "In password reset flow, skipping session change navigation")
                return
            }

            val currentRoute = navController.currentDestination?.route
            Log.d(TAG, "Session authenticated, current route: $currentRoute")

            // Skip navigation if we're on a debug screen
            if (currentRoute in debugRoutes) {
                Log.d(TAG, "On debug screen, skipping session change navigation")
                return
            }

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
            val currentRoute = navController.currentDestination?.route
            if (currentRoute in debugRoutes) {
                Log.d(TAG, "On debug screen, skipping session change navigation")
                return
            }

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
            val currentRoute = navController.currentDestination?.route
            if (currentRoute in debugRoutes) {
                Log.d(TAG, "On debug screen, skipping session change navigation")
                return
            }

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
