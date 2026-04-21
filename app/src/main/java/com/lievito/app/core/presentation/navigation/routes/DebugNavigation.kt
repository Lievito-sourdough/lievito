package com.lievito.app.core.presentation.navigation.routes

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.lievito.app.core.debug.presentation.screens.DebugBakingScreen
import com.lievito.app.core.debug.presentation.screens.DebugFollowersScreen
import com.lievito.app.core.debug.presentation.screens.DebugMenuScreen
import com.lievito.app.core.debug.presentation.screens.ImagePickerTestScreen
import com.lievito.app.core.presentation.navigation.Screen
import com.lievito.app.core.presentation.navigation.components.rememberImagePickerConfig
import com.lievito.app.feature_preferences.presentation.screen.DebugPreferenceScreen
import com.lievito.app.feature_starters.presentation.screens.CreateStarterScreen
import com.lievito.app.feature_starters.presentation.screens.OverviewScreen
import com.lievito.app.feature_starters.presentation.screens.DetailsScreen
fun NavGraphBuilder.debugNavigation(navController: NavHostController) {
    composable(Screen.Debug.MENU) {
        DebugMenuScreen(
            onNavigateToImagePickerTest = { navController.navigate(Screen.Debug.IMAGEPICKERTEST) },
            onNavigateToDebugPreference = { navController.navigate(Screen.Debug.PREFERENCES) },
            onNavigateToHome = { navController.navigate(Screen.Home.MAIN) },
            onNavigateToDebugBaking = { navController.navigate(Screen.Debug.BAKING) },
            onNavigateToBakingList = { navController.navigate(Screen.Baking.listRoute()) },
            onNavigateToCreateStarter = {navController.navigate(Screen.Starter.CREATE)},
            onNavigateToStartersOverview = {navController.navigate(Screen.Starter.OVERVIEW)},
            onNavigateToStarterDetails = {navController.navigate(Screen.Starter.DETAILS)},
            onNavigateToBakingList = { navController.navigate(Screen.Baking.listRoute()) },
            onNavigateToDebugFollowers = { navController.navigate(Screen.Debug.FOLLOWERS) }
        )
    }

    composable(Screen.Debug.FOLLOWERS) {
        DebugFollowersScreen(onNavigateBack = { navController.popBackStack() })
    }

    composable(Screen.Debug.BAKING) {
        DebugBakingScreen(
            onNavigateBack = { navController.popBackStack() },
            onStartBaking = { recipeId ->
                navController.navigate(Screen.Baking.sessionNewRoute(recipeId))
            }
        )
    }

    composable(Screen.Debug.IMAGEPICKERTEST) {
        val imagePickerConfig = rememberImagePickerConfig()

        ImagePickerTestScreen(
            onNavigateBack = { navController.popBackStack() },
            cameraState = imagePickerConfig.cameraState,
            galleryState = imagePickerConfig.galleryState
        )
    }

    composable(Screen.Debug.PREFERENCES) {
        DebugPreferenceScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }

    composable(Screen.Starter.CREATE) {
        CreateStarterScreen(
            onNavigateBack = {navController.popBackStack()}
        )
    }
    composable(Screen.Starter.DETAILS){
        DetailsScreen(
            onNavigateBack = {navController.popBackStack()}
        )
    }
    composable (Screen.Starter.OVERVIEW){
       OverviewScreen(
           onNavigateToDetailScreen = { starterId ->
               navController.navigate("starter_details/$starterId")},
           onNavigateToCreateStarterScreen = {navController.navigate(Screen.Starter.CREATE)}
       )
    }
}
