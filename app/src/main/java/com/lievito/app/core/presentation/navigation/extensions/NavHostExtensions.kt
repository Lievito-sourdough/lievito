package com.lievito.app.core.presentation.navigation.extensions

import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.lievito.app.core.presentation.navigation.Screen

fun NavController.popUpToFeed() {
    navigate(Screen.Post.FEED) {
        popUpTo(Screen.Post.FEED) { inclusive = true }
    }
}

fun NavController.popUpToWelcome() {
    navigate(Screen.Auth.WELCOME) {
        popUpTo(graph.startDestinationId) {
            inclusive = true
        }
    }
}

fun NavHostController.isCurrentRoute(route: String): Boolean {
    return currentDestination?.route == route
}

fun String?.isOnProtectedRoute(): Boolean {
    if (this == null) return false
    return protectedRoutes.any { route -> this == route || this.startsWith(route) }
}

private val protectedRoutes = setOf(
    Screen.Recipe.CREATE,
    Screen.Recipe.LIST,
    "recipe_detail/",
    "edit_recipe/",
    Screen.Post.FEED,
    Screen.Post.NEW_EDIT,
    Screen.Debug.MENU,
    Screen.Debug.IMAGEPICKERTEST,
    Screen.Starter.CREATE,
    Screen.Starter.DETAILS,
    Screen.Starter.EDIT,
    "profile/",
    Screen.Profile.ME,
    Screen.Profile.SEARCH,
    Screen.Profile.EDIT,
    Screen.Profile.SETTINGS,
    Screen.Profile.PRIVACY_SETTINGS,
)
