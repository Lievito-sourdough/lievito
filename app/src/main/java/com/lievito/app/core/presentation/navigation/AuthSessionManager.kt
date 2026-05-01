package com.lievito.app.core.presentation.navigation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import com.lievito.app.core.presentation.navigation.extensions.isCurrentRoute
import com.lievito.app.core.presentation.navigation.extensions.isOnProtectedRoute
import com.lievito.app.feature_onboarding.domain.usecase.SessionValidationResult
import com.lievito.app.feature_onboarding.domain.usecase.ValidateSessionUseCase
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.SerialName

private const val TAG = "AuthSessionManager"

@Composable
fun rememberAuthSessionManager(
    supabaseClient: SupabaseClient,
    validateSessionUseCase: ValidateSessionUseCase,
    pendingDeepLink: String? = null,
): AuthSessionManager {
    return remember {
        AuthSessionManager(supabaseClient, validateSessionUseCase, pendingDeepLink)
    }
}

private fun NavHostController.navigatePopUpToFeed() {
    navigate(Screen.Post.FEED) {
        popUpTo(graph.startDestinationId) { inclusive = true }
    }
}

private fun NavHostController.navigatePopUpToWelcome() {
    navigate(Screen.Auth.WELCOME) {
        popUpTo(graph.startDestinationId) { inclusive = true }
    }
}

/**
 * Observes if user session changes. handling user not existing, login, register etc.
 */
class AuthSessionManager(
    private val supabaseClient: SupabaseClient,
    private val validateSessionUseCase: ValidateSessionUseCase,
    private val pendingDeepLink: String?,
) {
    private var _isFirstEmission = true
    private var isPasswordResetFlow by mutableStateOf(false)

    val isFirstEmission: Boolean get() = _isFirstEmission

    val initialDestination: String by lazy {
        Log.d(TAG, "Determining initial destination, pendingDeepLink: $pendingDeepLink")

        val reset = pendingDeepLink?.contains("reset") == true
        val loginCallback = pendingDeepLink?.contains("login-callback") == true
        val typeRecovery = pendingDeepLink?.contains("type=recovery") == true



        if (reset || loginCallback && typeRecovery) {
            isPasswordResetFlow = true
            return@lazy Screen.Auth.RESETPASSWORD
        }

        val session = supabaseClient.auth.currentSessionOrNull()

        when {
            session == null -> Screen.Auth.WELCOME
            !isProfileCompleteBlocking(session.user?.id) -> Screen.Auth.COMPLETEPROFILE
            else -> Screen.Post.FEED
        }
    }

    fun markHandled() {
        _isFirstEmission = false
    }

    @Composable
    fun ObserveSessionChanges(navController: NavHostController) {
        LaunchedEffect(Unit) {
            supabaseClient.auth.sessionStatus.collectLatest { status ->
                val currentRoute = navController.currentDestination?.route

                if (_isFirstEmission || currentRoute.isOnProtectedRoute()) {
                    markHandled()
                    return@collectLatest
                }

                handleSessionChange(status, navController)
            }
        }
    }

    private suspend fun handleSessionChange(
        status: SessionStatus,
        navController: NavHostController
    ) {
        when (status) {
            is SessionStatus.Authenticated -> handleAuthenticated(navController)
            is SessionStatus.NotAuthenticated -> handleNotAuthenticated(status, navController)
            is SessionStatus.RefreshFailure -> handleRefreshFailure(navController)
            else -> {}
        }
    }

    private fun handleAuthenticated(navController: NavHostController) {
        if (isPasswordResetFlow) return

        val userId = supabaseClient.auth.currentSessionOrNull()?.user?.id ?: return

        when {
            !isProfileComplete(userId) && !navController.isCurrentRoute(Screen.Auth.COMPLETEPROFILE) -> {
                navController.navigate(Screen.Auth.COMPLETEPROFILE) {
                    popUpTo(navController.graph.startDestinationId) { inclusive = true }
                }
            }

            isProfileComplete(userId) && !navController.isCurrentRoute(Screen.Post.FEED) -> {
                navController.navigatePopUpToFeed()
            }
        }
    }

    private suspend fun handleNotAuthenticated(
        status: SessionStatus.NotAuthenticated,
        navController: NavHostController
    ) {
        if (navController.isCurrentRoute(Screen.Auth.COMPLETEPROFILE)) return

        if (status.isSignOut || !validateSessionWithServer()) {
            if (!navController.isCurrentRoute(Screen.Auth.WELCOME)) {
                navController.navigatePopUpToWelcome()
            }
        }
    }

    private suspend fun handleRefreshFailure(navController: NavHostController) {
        try {
            supabaseClient.auth.signOut()
        } catch (_: Exception) {
        }
        if (!navController.isCurrentRoute(Screen.Auth.WELCOME)) {
            navController.navigatePopUpToWelcome()
        }
    }

    private fun isProfileCompleteBlocking(userId: String?): Boolean {
        if (userId == null) return false
        return try {
            runBlocking {
                val profile = supabaseClient.postgrest["profiles"]
                    .select()
                    .decodeList<ProfileResponse>()
                    .find { it.userId == userId }

                profile != null && profile.username.isNotEmpty() && profile.displayName.isNotEmpty()
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun isProfileComplete(userId: String?): Boolean {
        return isProfileCompleteBlocking(userId)
    }

    private suspend fun validateSessionWithServer(): Boolean {
        return try {
            validateSessionUseCase.validate() is SessionValidationResult.Valid
        } catch (_: Exception) {
            false
        }
    }
}

@kotlinx.serialization.Serializable
private data class ProfileResponse(
    @SerialName("user_id")
    val userId: String,
    @SerialName("username")
    val username: String,
    @SerialName("display_name")
    val displayName: String
)
