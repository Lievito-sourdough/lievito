package com.lievito.app.feature_recipe.domain.model

import java.time.Instant

/**
 * Data class for a recipe.
 * @param id unique identifier for the recipe
 * @param author author of the recipe
 * @param name name of the recipe
 * @param description description of the recipe
 * @param images list of images for the recipe
 * @param isOfficial flag indicating if the recipe is official, can not be set by a user.
 * @param recipeType type of recipe (STARTER, SOURDOUGH, BREAD)
 * @param flourType type of flour used in the recipe
 * @param prepTimeMinutes preparation time in minutes
 * @param bakeTimeMinutes bake time in minutes
 * @param restTimeMinutes rest time in minutes
 * @param baseYield base yield of the recipe
 * @param ingredients list of ingredients for the recipe
 * @param steps list of steps for the recipe
 * @param tags list of tags for the recipe
 * @param createdAt timestamp when the recipe was created
 * @param updatedAt timestamp when the recipe was last updated
 */
data class Recipe(
    val id: String,
    val author: UserRef?,
    val name: String,
    val description: String?,
    val images: List<RecipeImage>,
    val isOfficial: Boolean,
    val recipeType: RecipeType,
    val flourType: FlourType?,
    val prepTimeMinutes: Int?,
    val bakeTimeMinutes: Int?,
    val restTimeMinutes: Int?,
    val baseYield: Int,
    val rating: Float?,
    val ingredients: List<Ingredient>,
    val steps: List<RecipeStep>,
    val tags: List<Tag>,
    val createdAt: Instant,
    val updatedAt: Instant
) {
    val totalTimeMinutes: Int
        get() = listOfNotNull(
            prepTimeMinutes,
            bakeTimeMinutes,
            restTimeMinutes
        ).sum()

    val sortedSteps: List<RecipeStep>
        get() = steps.sortedBy { it.stepNumber }

    val sortedImages: List<RecipeImage>
        get() = images.sortedBy { it.displayOrder }

    val primaryImage: RecipeImage?
        get() = images.find { it.isPrimary } ?: images.minByOrNull { it.displayOrder }

    val imageUrls: List<String>
        get() = sortedImages.map { it.imageUrl }
}
