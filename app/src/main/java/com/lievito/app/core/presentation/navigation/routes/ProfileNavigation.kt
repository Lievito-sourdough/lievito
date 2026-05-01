package com.lievito.app.core.presentation.navigation.routes

import androidx.compose.material3.Text
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.lievito.app.core.presentation.navigation.Screen
import com.lievito.app.feature_profile.presentation.screen.ProfileScreen

fun NavGraphBuilder.profileNavigation(navController: NavController) {
    composable(
        route = Screen.Profile.DETAIL,
        arguments = listOf(navArgument("userId") { type = NavType.StringType })
    ) {
        ProfileScreen(
            onBackClick = { navController.popBackStack() },
            onEditProfileClick = { navController.navigate(Screen.Profile.EDIT) },
            onSettingsClick = { navController.navigate(Screen.Profile.SETTINGS) },
            onSearchClick = { navController.navigate(Screen.Profile.SEARCH) },
            onRecipeClick = { recipeId -> navController.navigate(Screen.Recipe.detailRoute(recipeId)) },
            onPostClick = { postId -> navController.navigate(Screen.Post.feedRoute(postId)) },
            onProfileClick = {  },
        )
    }

    composable(route = Screen.Profile.ME) {
        ProfileScreen(
            onBackClick = { navController.popBackStack() },
            onEditProfileClick = { navController.navigate(Screen.Profile.EDIT) },
            onSettingsClick = { navController.navigate(Screen.Profile.SETTINGS) },
            onSearchClick = { navController.navigate(Screen.Profile.SEARCH) },
            onRecipeClick = { recipeId -> navController.navigate(Screen.Recipe.detailRoute(recipeId)) },
            onPostClick = { postId -> navController.navigate(Screen.Post.feedRoute(postId)) },
            onProfileClick = {  },
        )
    }

    composable(route = Screen.Profile.EDIT) {
        // Placeholder for Edit Profile
        Text("Edit Profile Screen")
    }

    composable(route = Screen.Profile.SETTINGS) {
        // Placeholder for Settings
        Text("Settings Screen")
    }

    composable(route = Screen.Profile.SEARCH) {
        // Placeholder for Search
        Text("Search Profiles Screen")
    }
}
