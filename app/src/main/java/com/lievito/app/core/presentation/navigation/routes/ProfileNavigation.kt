package com.lievito.app.core.presentation.navigation.routes

import androidx.compose.material3.Text
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.lievito.app.core.presentation.navigation.Screen
import com.lievito.app.feature_profile.presentation.screen.EditProfileScreen
import com.lievito.app.feature_profile.presentation.screen.PrivacySettingsScreen
import com.lievito.app.feature_profile.presentation.screen.ProfileScreen
import com.lievito.app.feature_profile.presentation.screen.SearchProfilesScreen
import com.lievito.app.feature_profile.presentation.screen.SettingsScreen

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
            onLogout = {
                navController.navigate(Screen.Auth.WELCOME) {
                    popUpTo(0) { inclusive = true }
                }
            },
            showBackButton = true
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
            onLogout = {
                navController.navigate(Screen.Auth.WELCOME) {
                    popUpTo(0) { inclusive = true }
                }
            },
            showBackButton = false
        )
    }

    composable(route = Screen.Profile.EDIT) {
        EditProfileScreen(
            onBackClick = { navController.popBackStack() }
        )
    }

    composable(route = Screen.Profile.SETTINGS) {
        SettingsScreen(
            onBackClick = { navController.popBackStack() },
            onEditProfileClick = { navController.navigate(Screen.Profile.EDIT) },
            onPrivacySettingsClick = { navController.navigate(Screen.Profile.PRIVACY_SETTINGS) },
            onLogout = {
                navController.navigate(Screen.Auth.WELCOME) {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    }

    composable(route = Screen.Profile.PRIVACY_SETTINGS) {
        PrivacySettingsScreen(
            onBackClick = { navController.popBackStack() },
            onLogout = {
                navController.navigate(Screen.Auth.WELCOME) {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    }

    composable(route = Screen.Profile.SEARCH) {
        SearchProfilesScreen(
            onBackClick = { navController.popBackStack() },
            onNavigateToProfile = { userId ->
                navController.navigate(Screen.Profile.detailRoute(userId))
            }
        )
    }
}
