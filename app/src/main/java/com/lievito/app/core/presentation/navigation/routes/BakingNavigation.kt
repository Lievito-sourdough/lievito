package com.lievito.app.core.presentation.navigation.routes

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.lievito.app.core.presentation.navigation.Screen
import com.lievito.app.feature_baking.presentation.screens.BakingListScreen
import com.lievito.app.feature_baking.presentation.screens.BakingOverviewScreen
import com.lievito.app.feature_baking.presentation.screens.BakingSessionScreen

fun NavGraphBuilder.bakingNavigation(navController: NavHostController) {
    composable(Screen.Baking.LIST) {
        BakingListScreen(
            onNavigateBack = { navController.popBackStack() },
            onOpenBaking = { bakingId ->
                navController.navigate(Screen.Baking.sessionRoute(bakingId))
            },
            onStartNewBaking = { recipeId ->
                navController.navigate(Screen.Baking.sessionRoute("new:$recipeId"))
            }
        )
    }

    composable(
        route = Screen.Baking.SESSION,
        arguments = listOf(
            navArgument("bakingId") { type = NavType.StringType }
        ),
        deepLinks = listOf(
            navDeepLink { uriPattern = "lievito://baking/{bakingId}" }
        )
    ) {
        BakingSessionScreen(
            viewModel = hiltViewModel(),
            onBackClick = { navController.popBackStack() },
            onViewOverview = {
                val bakingId = it.arguments?.getString("bakingId") ?: return@BakingSessionScreen
                navController.navigate(Screen.Baking.overviewRoute(bakingId))
            },
            onNavigateHome = {
                navController.navigate(Screen.Post.FEED) {
                    popUpTo(Screen.Post.FEED) { inclusive = true }
                }
            },
            onNavigateToCreateStarter = { recipeId ->
                navController.navigate(Screen.Starter.createFromRecipeRoute(recipeId))
            }
        )
    }

    composable(
        route = Screen.Baking.OVERVIEW,
        arguments = listOf(
            navArgument("bakingId") { type = NavType.StringType }
        )
    ) {
        BakingOverviewScreen(
            viewModel = hiltViewModel(),
            onBackClick = { navController.popBackStack() }
        )
    }
}
