package com.lievito.app.feature_baking.presentation.contract

import com.lievito.app.feature_recipe.domain.model.Ingredient
import com.lievito.app.feature_recipe.domain.model.Recipe

data class BakingOverviewUiState(
    val recipe: Recipe? = null,
    val scaledIngredients: List<Ingredient> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentImageIndex: Int = 0
)

sealed class BakingOverviewEvent {
    data class OnImagePageChanged(val index: Int) : BakingOverviewEvent()
}
