package com.lievito.app.feature_baking.domain.usecase

import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_recipe.domain.model.Recipe
import com.lievito.app.feature_recipe.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for getting a recipe for a baking recipe.
 */
class GetRecipeForBakingUseCase @Inject constructor(
    private val recipeRepository: RecipeRepository
) {
    suspend operator fun invoke(recipeId: String): Flow<Resource<Recipe?>> {
        return recipeRepository.getRecipeById(recipeId)
    }
}
