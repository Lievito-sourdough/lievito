package com.lievito.app.core.presentation.navigation.routes

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.lievito.app.core.presentation.navigation.Screen
import com.lievito.app.core.presentation.navigation.components.rememberImagePickerConfig
import com.lievito.app.feature_recipe.domain.model.RecipeType
import com.lievito.app.feature_recipe.presentation.screens.CreateRecipeScreen
import com.lievito.app.feature_recipe.presentation.screens.EditRecipeScreen
import com.lievito.app.feature_recipe.presentation.screens.RecipeDetailScreen
import com.lievito.app.feature_recipe.presentation.screens.RecipeListScreen

fun NavGraphBuilder.recipeNavigation(navController: NavHostController) {
    composable(
        route = Screen.Recipe.LIST + "?recipeType={recipeType}",
        arguments = listOf(
            navArgument("recipeType") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }
        )
    ) { backStackEntry ->
        val recipeTypeString = backStackEntry.arguments?.getString("recipeType")
        val recipeType = recipeTypeString?.runCatching {
            RecipeType.valueOf(this)
        }?.getOrNull()

        RecipeListScreen(
            viewModel = hiltViewModel(),
            onRecipeClick = { navController.navigate(Screen.Recipe.detailRoute(it)) },
            onCreateClick = { navController.navigate(Screen.Recipe.CREATE) },
            onBackClick = { navController.popBackStack() },
            initialRecipeType = recipeType,
            onBakeClick = { recipeId ->
                navController.navigate(Screen.Baking.sessionNewRoute(recipeId))
            }
        )
    }

    composable(Screen.Recipe.CREATE) {
        val imagePickerConfig = rememberImagePickerConfig()

        CreateRecipeScreen(
            viewModel = hiltViewModel(),
            onNavigateBack = { navController.popBackStack() },
            onSaveSuccess = { recipeId ->
                navController.popBackStack()
                navController.navigate(Screen.Recipe.detailRoute(recipeId)) {
                    popUpTo(Screen.Recipe.LIST)
                }
            },
            cameraState = imagePickerConfig.cameraState,
            galleryState = imagePickerConfig.galleryState
        )
    }

    composable(
        route = Screen.Recipe.DETAIL,
        arguments = listOf(navArgument("recipeId") { type = NavType.StringType }),
        deepLinks = listOf(
            navDeepLink { uriPattern = "lievito://recipe/{recipeId}" }
        )
    ) { backStackEntry ->
        val recipeId = backStackEntry.arguments?.getString("recipeId") ?: return@composable

        RecipeDetailScreen(
            viewModel = hiltViewModel(),
            onBackClick = {
                navController.navigate(Screen.Recipe.LIST) {
                    popUpTo(Screen.Recipe.LIST) { inclusive = true }
                }
            },
            onEditClick = { navController.navigate(Screen.Recipe.editRoute(it)) },
            onBakeClick = { recipeId ->
                navController.navigate(Screen.Baking.sessionNewRoute(recipeId))
            },
            onBakeSourdough = { recipeId ->
                navController.navigate(Screen.Baking.sessionNewRoute(recipeId))
            },
            onBrowseRecipes = { type ->
                navController.navigate("${Screen.Recipe.LIST}?recipeType=${type.name}")
            }
        )
    }

    composable(
        route = Screen.Recipe.EDIT,
        arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
    ) {
        val imagePickerConfig = rememberImagePickerConfig()

        EditRecipeScreen(
            onNavigateBack = { navController.popBackStack() },
            onSaveSuccess = { recipeId ->
                navController.popBackStack()
                navController.navigate(Screen.Recipe.detailRoute(recipeId)) {
                    popUpTo(Screen.Recipe.LIST)
                }
            },
            cameraState = imagePickerConfig.cameraState,
            galleryState = imagePickerConfig.galleryState
        )
    }
}
