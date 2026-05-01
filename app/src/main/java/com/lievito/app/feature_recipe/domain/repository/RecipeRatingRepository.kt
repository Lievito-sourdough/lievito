package com.lievito.app.feature_recipe.domain.repository

import com.lievito.app.core.domain.model.Resource
import kotlinx.coroutines.flow.Flow

interface RecipeRatingRepository {
    suspend fun getUserRating(recipeId: String, userId: String): Flow<Resource<Int?>>
    suspend fun upsertRating(recipeId: String, userId: String, rating: Int): Flow<Resource<Boolean>>
}