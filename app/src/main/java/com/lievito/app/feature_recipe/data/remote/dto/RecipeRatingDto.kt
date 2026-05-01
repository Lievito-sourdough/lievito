package com.lievito.app.feature_recipe.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RecipeRatingDto(
    val id: String,
    @SerialName("user_id") val userId: String,
    @SerialName("recipe_id") val recipeId: String,
    val rating: Int,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String
)

@Serializable
data class RecipeRatingInsertDto(
    @SerialName("user_id") val userId: String,
    @SerialName("recipe_id") val recipeId: String,
    val rating: Int
)