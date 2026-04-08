package com.lievito.app.feature_recipe.domain.model

/**
 * Data class for a recipe image.
 * @param id unique identifier for the image
 * @param recipeId unique identifier for the recipe the image belongs to
 * @param imageUrl url to the image
 * @param displayOrder order of the image in the recipe
 */
data class RecipeImage(
    val id: String,
    val recipeId: String,
    val imageUrl: String,
    val displayOrder: Int,
    val isPrimary: Boolean
)
