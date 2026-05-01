package com.lievito.app.feature_recipe.domain.usecase

import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_recipe.domain.repository.RecipeRatingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class UpsertRecipeRatingUseCase @Inject constructor(
    private val repository: RecipeRatingRepository
) {
    suspend operator fun invoke(recipeId: String, userId: String, rating: Int): Flow<Resource<Boolean>> {
        return repository.upsertRating(recipeId, userId, rating)
    }
}