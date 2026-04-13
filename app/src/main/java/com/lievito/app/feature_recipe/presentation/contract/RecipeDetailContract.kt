package com.lievito.app.feature_recipe.presentation.contract

import com.lievito.app.feature_recipe.domain.model.Recipe

/**
 * UI State for RecipeDetailScreen.
 *
 * @property recipe The full recipe details
 * @property isLoading Whether recipe is being loaded
 * @property error Error message if any
 * @property currentImageIndex Currently viewed image index (for carousel)
 * @property showDeleteConfirmation Whether to show delete confirmation dialog
 */
data class RecipeDetailUiState(
    val recipe: Recipe? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentImageIndex: Int = 0,
    val showDeleteConfirmation: Boolean = false
)

/**
 * User events for RecipeDetailScreen.
 */
sealed class RecipeDetailEvent {
    data object OnBackClick : RecipeDetailEvent()
    data object OnEditClick : RecipeDetailEvent()
    data object OnDeleteClick : RecipeDetailEvent()
    data object OnConfirmDelete : RecipeDetailEvent()
    data object OnCancelDelete : RecipeDetailEvent()
    data object OnShareClick : RecipeDetailEvent()
    data class OnImagePageChanged(val index: Int) : RecipeDetailEvent()
    data class OnStepComplete(val stepIndex: Int) : RecipeDetailEvent()
    data object OnFavoriteClick : RecipeDetailEvent()
    data object OnAuthorClick : RecipeDetailEvent()
}

/**
 * Side effects/intents for RecipeDetailScreen.
 */
sealed class RecipeDetailIntent {
    data object NavigateBack : RecipeDetailIntent()
    data class NavigateToEdit(val recipeId: String) : RecipeDetailIntent()
    data object NavigateToAuthorProfile : RecipeDetailIntent()
    data class ShareRecipe(val recipe: Recipe) : RecipeDetailIntent()
    data object DeleteConfirmed : RecipeDetailIntent()
}
