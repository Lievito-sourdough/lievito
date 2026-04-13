package com.lievito.app.feature_recipe.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lievito.app.feature_imagepicker.presentation.components.CameraPickerState
import com.lievito.app.feature_imagepicker.presentation.components.GalleryPickerState
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormEvent
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormIntent
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormUiState
import com.lievito.app.feature_recipe.presentation.viewmodel.EditRecipeViewModel
import kotlinx.coroutines.flow.Flow

@Composable
fun EditRecipeScreen(
    onNavigateBack: () -> Unit,
    onSaveSuccess: (String) -> Unit,
    viewModel: EditRecipeViewModel = hiltViewModel(),
    cameraState: CameraPickerState? = null,
    galleryState: GalleryPickerState? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    EditRecipeScreenContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onIntent = viewModel.intent,
        onNavigateBack = onNavigateBack,
        onSaveSuccess = onSaveSuccess,
        cameraState = cameraState,
        galleryState = galleryState
    )
}

@Composable
fun EditRecipeScreenContent(
    uiState: RecipeFormUiState,
    onEvent: (RecipeFormEvent) -> Unit,
    onIntent: Flow<RecipeFormIntent>,
    onNavigateBack: () -> Unit,
    onSaveSuccess: (String) -> Unit,
    modifier: Modifier = Modifier,
    cameraState: CameraPickerState? = null,
    galleryState: GalleryPickerState? = null
) {
    LaunchedEffect(Unit) {
        onIntent.collect { intent ->
            when (intent) {
                is RecipeFormIntent.SaveSuccess -> onSaveSuccess(intent.recipeId)
                is RecipeFormIntent.NavigateBack -> onNavigateBack()
                is RecipeFormIntent.ShowError -> { /* Handle error */
                }
            }
        }
    }

    CreateRecipeScreenContent(
        uiState = uiState,
        onEvent = onEvent,
        onIntent = onIntent,
        onNavigateBack = onNavigateBack,
        onSaveSuccess = onSaveSuccess,
        initialStep = 0,
        modifier = modifier,
        cameraState = cameraState,
        galleryState = galleryState
    )
}
