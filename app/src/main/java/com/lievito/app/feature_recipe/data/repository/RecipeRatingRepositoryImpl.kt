package com.lievito.app.feature_recipe.data.repository

import android.util.Log
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_recipe.data.remote.dto.RecipeRatingDto
import com.lievito.app.feature_recipe.data.remote.dto.RecipeRatingInsertDto
import com.lievito.app.feature_recipe.domain.repository.RecipeRatingRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class RecipeRatingRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : RecipeRatingRepository {

    companion object {
        private const val TAG = "RecipeRatingRepository"
    }

    override suspend fun getUserRating(recipeId: String, userId: String): Flow<Resource<Int?>> = flow {
        emit(Resource.Loading)
        try {
            Log.d(TAG, "Fetching rating for recipe $recipeId, user $userId")
            val response = supabaseClient.postgrest["recipe_ratings"].select {
                filter { eq("recipe_id", recipeId) }
                filter { eq("user_id", userId) }
            }
            val ratingDto = response.decodeSingleOrNull<RecipeRatingDto>()
            val rating = ratingDto?.rating
            Log.d(TAG, "User rating: $rating")
            emit(Resource.Success(rating))
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get rating: ${e.message}", e)
            emit(Resource.Error(e.message ?: "Failed to get rating"))
        }
    }

    override suspend fun upsertRating(recipeId: String, userId: String, rating: Int): Flow<Resource<Boolean>> = flow {
        emit(Resource.Loading)
        try {
            Log.d(TAG, "Upserting rating for recipe $recipeId, user $userId, rating $rating")

            val existingResponse = supabaseClient.postgrest["recipe_ratings"].select {
                filter { eq("recipe_id", recipeId) }
                filter { eq("user_id", userId) }
            }
            val existingRating = existingResponse.decodeSingleOrNull<RecipeRatingDto>()

            if (existingRating != null) {
                Log.d(TAG, "Updating existing rating: ${existingRating.id}")
                supabaseClient.postgrest["recipe_ratings"].update(
                    RecipeRatingInsertDto(userId = userId, recipeId = recipeId, rating = rating)
                ) {
                    filter { eq("id", existingRating.id) }
                }
            } else {
                Log.d(TAG, "Inserting new rating")
                supabaseClient.postgrest["recipe_ratings"].insert(
                    RecipeRatingInsertDto(userId = userId, recipeId = recipeId, rating = rating)
                )
            }

            Log.d(TAG, "Rating saved successfully")
            emit(Resource.Success(true))
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save rating: ${e.message}", e)
            emit(Resource.Error(e.message ?: "Failed to save rating"))
        }
    }
}