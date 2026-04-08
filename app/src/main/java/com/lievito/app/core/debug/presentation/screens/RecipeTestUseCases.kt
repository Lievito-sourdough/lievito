package com.lievito.app.core.debug.presentation.screens

import com.lievito.app.feature_recipe.domain.usecase.CreateRecipeUseCase
import com.lievito.app.feature_recipe.domain.usecase.DeleteRecipeUseCase
import com.lievito.app.feature_recipe.domain.usecase.GetRecipesUseCase
import com.lievito.app.feature_recipe.domain.usecase.GetTagsUseCase

// TODO: will be removed
data class RecipeTestUseCases(
    val getRecipesUseCase: GetRecipesUseCase,
    val createRecipeUseCase: CreateRecipeUseCase,
    val deleteRecipeUseCase: DeleteRecipeUseCase,
    val getTagsUseCase: GetTagsUseCase
)
