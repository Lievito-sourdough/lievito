package com.lievito.app.feature_recipe.domain.model

/**
 * Data class for filtering and pagination of recipes.
 * @param tags list of tag names or IDs to filter by
 * @param isOfficial flag indicating if the recipe is official
 * @param searchQuery string to search for in the recipe name or description
 * @param recipeType filter by recipe type (STARTER, SOURDOUGH, BREAD)
 * @param cursor ID of the last recipe from previous page (for cursor-based pagination)
 * @param limit number of recipes to return per page
 */
data class RecipeFilters(
    val tags: List<String> = emptyList(),
    val isOfficial: Boolean? = null,
    val searchQuery: String? = null,
    val recipeType: RecipeType? = null,
    val authorId: String? = null,
    val cursor: String? = null,
    val limit: Int = 20
)

data class RecipePage(
    val recipes: List<Recipe>,
    val nextCursor: String?,
    val totalCount: Int? = null
) {
    val hasMore: Boolean get() = nextCursor != null
}

