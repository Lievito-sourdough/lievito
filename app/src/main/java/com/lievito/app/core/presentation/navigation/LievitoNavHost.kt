package com.lievito.app.core.presentation.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.lievito.app.BuildConfig
import com.lievito.app.core.presentation.navigation.routes.authNavigation
import com.lievito.app.core.presentation.navigation.routes.bakingNavigation
import com.lievito.app.core.presentation.navigation.routes.debugNavigation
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

    val motionScheme = MaterialTheme.motionScheme

    NavHost(
        navController = navController,
        startDestination = authSessionManager.initialDestination,
        modifier = modifier,
        enterTransition = {
            scaleIn(
                initialScale = 0.9f,
                animationSpec = motionScheme.slowSpatialSpec()
            ) + fadeIn(animationSpec = motionScheme.slowEffectsSpec())
        },
        exitTransition = {
            scaleOut(
                targetScale = 1.1f,
                animationSpec = motionScheme.slowSpatialSpec()
            ) + fadeOut(animationSpec = motionScheme.slowEffectsSpec())
        },
        popEnterTransition = {
            scaleIn(
                initialScale = 1.1f,
                animationSpec = motionScheme.slowSpatialSpec()
            ) + fadeIn(animationSpec = motionScheme.slowEffectsSpec())
        },
        popExitTransition = {
            scaleOut(
                targetScale = 0.9f,
                transformOrigin = TransformOrigin.Center,
                animationSpec = motionScheme.slowSpatialSpec()
            ) + fadeOut(animationSpec = motionScheme.slowEffectsSpec())
        }
    ) {
        authNavigation(navController)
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
