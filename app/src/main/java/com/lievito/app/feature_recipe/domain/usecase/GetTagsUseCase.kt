package com.lievito.app.feature_recipe.domain.usecase

import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_recipe.domain.model.Tag
import com.lievito.app.feature_recipe.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for getting a list of tags.
 * @param repository repository for recipes
 */
class GetTagsUseCase @Inject constructor(
    private val repository: RecipeRepository
) {
    suspend operator fun invoke(): Flow<Resource<List<Tag>>> {
        return repository.getTags()
    }
}
