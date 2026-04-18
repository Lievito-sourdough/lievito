package com.lievito.app.core.presentation.navigation.routes

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.lievito.app.core.presentation.home.HomeScreen
import com.lievito.app.core.presentation.navigation.Screen
import com.lievito.app.core.presentation.navigation.extensions.popUpToWelcome

fun NavGraphBuilder.homeNavigation(navController: NavHostController) {
    composable(Screen.Home.MAIN) {
        HomeScreen(
            onNavigateToWelcome = {
                navController.popUpToWelcome()
            },
            onNavigateToPosts = {
                navController.navigate(Screen.Post.FEED)
            }
        )
    }
}
