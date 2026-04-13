package com.lievito.app.feature_recipe.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Data transfer object for a recipe.
 */
@Serializable
data class RecipeDto(
    val id: String,
    @SerialName("user_id") val userId: String? = null,
    val name: String,
    val description: String? = null,
    @SerialName("is_official") val isOfficial: Boolean = false,
    @SerialName("recipe_type") val recipeType: String = "BREAD",
    @SerialName("flour_type") val flourType: String? = null,
    @SerialName("prep_time_minutes") val prepTimeMinutes: Int? = null,
    @SerialName("bake_time_minutes") val bakeTimeMinutes: Int? = null,
    @SerialName("rest_time_minutes") val restTimeMinutes: Int? = null,
    @SerialName("base_yield") val baseYield: Int = 1,
    @SerialName("rating") val rating: Float? = null,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
    val ingredients: List<IngredientDto> = emptyList(),
    val steps: List<RecipeStepDto> = emptyList(),
    val tags: List<TagDto> = emptyList(),
    val images: List<RecipeImageDto> = emptyList(),
    val author: UserRefDto? = null
)

/**
 * Data transfer object for creating a recipe.
 */
@Serializable
data class RecipeInsertDto(
    @SerialName("user_id") val userId: String,
    val name: String,
    val description: String? = null,
    @SerialName("is_official") val isOfficial: Boolean = false,
    @SerialName("recipe_type") val recipeType: String = "BREAD",
    @SerialName("flour_type") val flourType: String? = null,
    @SerialName("prep_time_minutes") val prepTimeMinutes: Int? = null,
    @SerialName("bake_time_minutes") val bakeTimeMinutes: Int? = null,
    @SerialName("rest_time_minutes") val restTimeMinutes: Int? = null,
    @SerialName("base_yield") val baseYield: Int = 1
)

/**
 * Data transfer object for an ingredient.
 */
@Serializable
data class IngredientDto(
    val id: String,
    @SerialName("recipe_id") val recipeId: String,
    val name: String,
    val grams: Float? = null,
    val milliliters: Float? = null,
    val percentage: Float? = null,
    @SerialName("is_flexible") val isFlexible: Boolean = false,
    @SerialName("display_order") val displayOrder: Int = 0
)

/**
 * Data transfer object for creating an ingredient.
 */
@Serializable
data class IngredientInsertDto(
    @SerialName("recipe_id") val recipeId: String,
    val name: String,
    val grams: Float? = null,
    @SerialName("milliliters") val milliliters: Float? = null,
    val percentage: Float? = null,
    @SerialName("is_flexible") val isFlexible: Boolean = false,
    @SerialName("display_order") val displayOrder: Int = 0
)

/**
 * Data transfer object for a recipe step.
 */
@Serializable
data class RecipeStepDto(
    val id: String,
    @SerialName("recipe_id") val recipeId: String,
    @SerialName("step_number") val stepNumber: Int,
    val title: String? = null,
    val instruction: String,
    @SerialName("duration_minutes") val durationMinutes: Int? = null,
    @SerialName("image_url") val imageUrl: String? = null
)

/**
 * Data transfer object for creating a recipe step.
 */
@Serializable
data class RecipeStepInsertDto(
    @SerialName("recipe_id") val recipeId: String,
    @SerialName("step_number") val stepNumber: Int,
    val title: String? = null,
    val instruction: String,
    @SerialName("duration_minutes") val durationMinutes: Int? = null,
    @SerialName("image_url") val imageUrl: String? = null
)

/**
 * Data transfer object for a tag.
 */
@Serializable
data class TagDto(
    val id: String,
    val name: String
)

/**
 * Data transfer object for creating a tag.
 */
@Serializable
data class RecipeTagDto(
    @SerialName("recipe_id") val recipeId: String,
    @SerialName("tag_id") val tagId: String
)

/**
 * Data transfer object for creating a tag.
 */
@Serializable
data class RecipeTagInsertDto(
    @SerialName("recipe_id") val recipeId: String,
    @SerialName("tag_id") val tagId: String
)

/**
 * Data transfer object for a user reference.
 */
@Serializable
data class UserRefDto(
    @SerialName("user_id") val userId: String,
    val username: String,
    @SerialName("display_name") val displayName: String,
    @SerialName("avatar_url") val avatarUrl: String? = null
)

/**
 * Data transfer object for a recipe image.
 */
@Serializable
data class RecipeImageDto(
    val id: String,
    @SerialName("recipe_id") val recipeId: String,
    @SerialName("image_url") val imageUrl: String,
    @SerialName("display_order") val displayOrder: Int = 0,
    @SerialName("is_primary") val isPrimary: Boolean = false
)

/**
 * Data transfer object for creating a recipe image.
 */
@Serializable
data class RecipeImageInsertDto(
    @SerialName("recipe_id") val recipeId: String,
    @SerialName("image_url") val imageUrl: String,
    @SerialName("display_order") val displayOrder: Int = 0,
    @SerialName("is_primary") val isPrimary: Boolean = false
)

/**
 * Data transfer object for a profile.
 */
@Serializable
data class ProfileDto(
    @SerialName("user_id") val userId: String,
    @SerialName("display_name") val displayName: String,
    @SerialName("profile_picture") val profilePicture: String? = null,
    val username: String = ""
)
