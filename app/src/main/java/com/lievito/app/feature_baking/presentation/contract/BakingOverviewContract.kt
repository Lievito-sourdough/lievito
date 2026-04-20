package com.lievito.app.feature_baking.presentation.contract

import com.lievito.app.feature_recipe.domain.model.Ingredient
import com.lievito.app.feature_recipe.domain.model.Recipe

/**
 * Data class representing the state of the baking overview screen.
 */
data class BakingOverviewUiState(
    val recipe: Recipe? = null,
    val scaledIngredients: List<Ingredient> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentImageIndex: Int = 0
)

/**
 * Sealed class representing the different events that can occur in the baking overview screen.
 */
sealed class BakingOverviewEvent {
    data class OnImagePageChanged(val index: Int) : BakingOverviewEvent()
}
