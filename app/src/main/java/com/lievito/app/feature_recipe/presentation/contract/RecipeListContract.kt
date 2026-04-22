package com.lievito.app.feature_recipe.presentation.contract

import com.lievito.app.feature_recipe.domain.model.Recipe
import com.lievito.app.feature_recipe.domain.model.RecipeFilters
import com.lievito.app.feature_recipe.domain.model.RecipeType
import com.lievito.app.feature_recipe.domain.model.Tag

/**
 * UI State for RecipeListScreen.
 *
 * @property recipes List of recipes to display
 * @property isLoading Whether initial load is in progress
 * @property isLoadingMore Whether loading next page
 * @property error Error message if any
 * @property filters Current filter settings
 * @property availableTags All tags for filter options
 * @property hasMore Whether there are more pages to load
 */
enum class RecipeSortOrder {
    NEWEST, POPULAR
}

data class RecipeListUiState(
    val recipes: List<Recipe> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val filters: RecipeFilters = RecipeFilters(),
    val availableTags: List<Tag> = emptyList(),
    val hasMore: Boolean = false,
    val currentUserId: String? = null,
    val sortOrder: RecipeSortOrder = RecipeSortOrder.NEWEST
)

/**
 * User events for RecipeListScreen.
 */
sealed class RecipeListEvent {
    data class OnRecipeClick(val recipeId: String) : RecipeListEvent()
    data object OnCreateClick : RecipeListEvent()
    data object OnRefresh : RecipeListEvent()
    data object OnLoadMore : RecipeListEvent()
    data class OnSearchQueryChange(val query: String) : RecipeListEvent()
    data class OnTagToggle(val tagId: String) : RecipeListEvent()
    data object OnClearFilters : RecipeListEvent()
    data class OnOfficialFilterToggle(val isOfficial: Boolean?) : RecipeListEvent()
    data class OnRecipeTypeToggle(val recipeType: RecipeType?) : RecipeListEvent()
    data class OnSortOrderChange(val sortOrder: RecipeSortOrder) : RecipeListEvent()
}

/**
 * Side effects/intents for RecipeListScreen.
 */
sealed class RecipeListIntent {
    data class NavigateToDetail(val recipeId: String) : RecipeListIntent()
    data object NavigateToCreate : RecipeListIntent()
}
