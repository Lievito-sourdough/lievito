package com.lievito.app.feature_recipe.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormEvent
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormIntent
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormUiState
import com.lievito.app.feature_recipe.presentation.viewmodel.EditRecipeViewModel

/**
 * Screen for editing an existing recipe.
 *
 * TODO: Implement actual design
 * - Same as CreateRecipeScreen but pre-populated with recipe data
 * - Load recipe on init
 *
 * @param viewModel The ViewModel for this screen
 * @param onNavigateBack Callback when navigation back
 * @param onSaveSuccess Callback when recipe is saved successfully
 * @param modifier Optional modifier
 */
@Composable
fun EditRecipeScreen(
    viewModel: EditRecipeViewModel,
    onNavigateBack: () -> Unit,
    onSaveSuccess: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.intent.collect { intent ->
            when (intent) {
                is RecipeFormIntent.NavigateBack -> onNavigateBack()
                is RecipeFormIntent.SaveSuccess -> onSaveSuccess(intent.recipeId)
                is RecipeFormIntent.ShowError -> {
                    // TODO: Show error snackbar
                }
            }
        }
    }

    RecipeFormScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        title = "Edit Recipe",
        modifier = modifier
    )
}
