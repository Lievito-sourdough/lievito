package com.lievito.app.feature_recipe.domain.model

/**
 * Represents a single image associated with a recipe.
 * Note: recipeId is NOT in domain model - the parent Recipe provides context.
 *
 * @param id unique identifier for the image
 * @param imageUrl URL to the image
 * @param displayOrder order of the image in the recipe (0 = first)
 * @param isPrimary true if this is the primary/thumbnail image
 */
data class RecipeImage(
    val id: String,
    val imageUrl: String,
    val displayOrder: Int,
    val isPrimary: Boolean
)
