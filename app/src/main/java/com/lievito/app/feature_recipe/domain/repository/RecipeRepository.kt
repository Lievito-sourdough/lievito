package com.lievito.app.feature_recipe.domain.repository

import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_recipe.domain.model.Recipe
import com.lievito.app.feature_recipe.domain.model.RecipeFilters
import com.lievito.app.feature_recipe.domain.model.RecipePage
import com.lievito.app.feature_recipe.domain.model.Tag
import kotlinx.coroutines.flow.Flow

/**
 * Interface for a recipe repository.
 * @see com.lievito.app.feature_recipe.data.repository.RecipeRepositoryImpl for implementation details
 */
interface RecipeRepository {
    suspend fun getRecipes(filters: RecipeFilters?): Flow<Resource<RecipePage>>
    suspend fun getRecipeById(id: String): Flow<Resource<Recipe?>>
    suspend fun createRecipe(recipe: Recipe): Flow<Resource<String>>
    suspend fun updateRecipe(recipe: Recipe): Flow<Resource<Boolean>>
    suspend fun deleteRecipe(id: String): Flow<Resource<Boolean>>
    suspend fun getTags(): Flow<Resource<List<Tag>>>
}

