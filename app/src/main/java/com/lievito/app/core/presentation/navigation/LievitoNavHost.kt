package com.lievito.app.core.presentation.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.lievito.app.BuildConfig
import com.lievito.app.core.presentation.navigation.routes.authNavigation
import com.lievito.app.core.presentation.navigation.routes.bakingNavigation
import com.lievito.app.core.presentation.navigation.routes.debugNavigation
import com.lievito.app.core.presentation.navigation.routes.homeNavigation
import com.lievito.app.core.presentation.navigation.routes.recipeNavigation
import com.lievito.app.core.presentation.navigation.routes.postsNavigation
import com.lievito.app.core.presentation.navigation.routes.starterNavigation
import com.lievito.app.core.presentation.navigation.routes.profileNavigation
import com.lievito.app.feature_onboarding.domain.usecase.ValidateSessionUseCase
import io.github.jan.supabase.SupabaseClient

@Composable
fun LievitoNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    bottomBarVisible: Boolean = true,
    supabaseClient: SupabaseClient,
    validateSessionUseCase: ValidateSessionUseCase,
    pendingDeepLink: String? = null,
    onDeepLinkHandled: (() -> Unit)? = null,
) {
    val authSessionManager = rememberAuthSessionManager(
        supabaseClient = supabaseClient,
        validateSessionUseCase = validateSessionUseCase,
        pendingDeepLink = pendingDeepLink
    )

    NavHost(
        navController = navController,
        startDestination = authSessionManager.initialDestination,
        modifier = modifier
    ) {
        authNavigation(navController)
        homeNavigation(navController)
        recipeNavigation(navController)
        postsNavigation(navController)
        bakingNavigation(navController)
        profileNavigation(navController)
        starterNavigation(navController)

        if (BuildConfig.DEBUG) {
            debugNavigation(navController)
        }
    }

    authSessionManager.ObserveSessionChanges(navController)
}
