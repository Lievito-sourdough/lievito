package com.lievito.app.core.presentation.navigation.routes

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.lievito.app.core.presentation.navigation.Screen
import com.lievito.app.feature_starters.presentation.screens.CreateStarterScreen
import com.lievito.app.feature_starters.presentation.screens.DetailsScreen
import com.lievito.app.feature_starters.presentation.screens.OverviewScreen

fun NavGraphBuilder.starterNavigation(navController: NavHostController) {
    composable(Screen.Starter.OVERVIEW){
        OverviewScreen(
            onNavigateToDetailScreen = { starterId ->
                navController.navigate(Screen.Starter.detailRoute(starterId))},
            onNavigateToCreateStarterScreen = {navController.navigate(Screen.Starter.CREATE)},
            onNavigateToMakeStarterScreen = {navController.navigate("${Screen.Recipe.LIST}?recipeType=STARTER")}
        )
    }

    composable(
        route = Screen.Starter.DETAILS,
        arguments = listOf(navArgument("starterId") { type = NavType.StringType }),
        deepLinks = listOf(
            navDeepLink { uriPattern = "lievito://starter/{starterId}" }
        )
    ) { backStackEntry ->
        val starterId = backStackEntry.arguments?.getString("starterId") ?: return@composable

        DetailsScreen(
            viewModel = hiltViewModel(),
            onNavigateBack = { android.util.Log.d("Navigation", "onNavigateBack called", Exception("Stack trace"))
                navController.popBackStack() },
            onNavigateToEdit = {navController.navigate("edit_starter/$starterId")}
        )
    }

    composable(Screen.Starter.CREATE) {
        CreateStarterScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }

    composable(
        route = Screen.Starter.EDIT,
        arguments = listOf(navArgument("starterId") { type = NavType.StringType })
    ) { backStackEntry ->
        val starterId = backStackEntry.arguments?.getString("starterId")
        CreateStarterScreen(
            starterId = starterId,
            onNavigateBack = { navController.popBackStack() }
        )
    }


}
