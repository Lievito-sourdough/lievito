package com.lievito.app.feature_recipe.domain.model

/**
 * Data class for filtering recipes.
 * @param tags list of tag names or IDs to filter by
 * @param isOfficial flag indicating if the recipe is official
 * @param searchQuery string to search for in the recipe name or description
 */
data class RecipeFilters(
    val tags: List<String> = emptyList(),
    val isOfficial: Boolean? = null,
    val searchQuery: String? = null
)
