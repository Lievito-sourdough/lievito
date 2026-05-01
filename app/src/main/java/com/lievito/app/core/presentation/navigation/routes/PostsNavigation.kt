package com.lievito.app.core.presentation.navigation.routes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.lievito.app.core.presentation.navigation.Screen
import com.lievito.app.feature_posts.presentation.screen.NewPostScreen
import com.lievito.app.feature_posts.presentation.screen.PostScreen

fun NavGraphBuilder.postsNavigation(navController: NavController) {
    composable(
        route = Screen.Post.FEED_WITH_POST,
        arguments = listOf(
            navArgument("postId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }
        )
    ) { backStackEntry ->
        val postId = backStackEntry.arguments?.getString("postId")

        var refreshTrigger by remember { mutableStateOf(false) }

        // Listen for result from NewPostScreen
        val navBackStackEntry = navController.currentBackStackEntry
        val savedStateHandle = navBackStackEntry?.savedStateHandle
        val shouldRefresh = savedStateHandle?.get<Boolean>("refresh") ?: false
        if (shouldRefresh) {
            refreshTrigger = true
            savedStateHandle.remove<Boolean>("refresh")
        }

        PostScreen(
            onNewPostClick = {
                navController.navigate(Screen.Post.newRoute())
            },
            onEditPostClick = { postId ->
                navController.navigate(Screen.Post.editRoute(postId))
            },
            refreshTrigger = refreshTrigger,
            onRefreshHandled = { refreshTrigger = false },
            onAuthorClick = { userId ->
                navController.navigate(Screen.Profile.detailRoute(userId))
            },
            initialPostId = postId
        )
    }

    composable(
        route = Screen.Post.NEW_EDIT,
        arguments = listOf(
            navArgument("postId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }
        )
    ) {
        NewPostScreen(
            onNavigateBack = { shouldRefresh ->
                if (shouldRefresh) {
                    navController.previousBackStackEntry?.savedStateHandle?.set("refresh", true)
                }
                navController.popBackStack()
            }
        )
    }
}
