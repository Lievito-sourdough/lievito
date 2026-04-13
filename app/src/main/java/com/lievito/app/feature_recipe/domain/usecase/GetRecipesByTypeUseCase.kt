package com.lievito.app.feature_recipe.domain.usecase

import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_recipe.domain.model.RecipeFilters
import com.lievito.app.feature_recipe.domain.model.RecipePage
import com.lievito.app.feature_recipe.domain.model.RecipeType
import com.lievito.app.feature_recipe.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for getting recipes by type.
 * Useful for browsing related recipes (e.g., starters for sourdoughs).
 */
class GetRecipesByTypeUseCase @Inject constructor(
    private val repository: RecipeRepository
) {
    suspend operator fun invoke(
        recipeType: RecipeType,
        limit: Int = 10
    ): Flow<Resource<RecipePage>> {
        val filters = RecipeFilters(
            recipeType = recipeType,
            limit = limit
        )
        return repository.getRecipes(filters)
    }
}
