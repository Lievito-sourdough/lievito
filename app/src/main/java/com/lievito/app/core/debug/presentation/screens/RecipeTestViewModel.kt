package com.lievito.app.core.debug.presentation.screens

import androidx.lifecycle.ViewModel
import com.lievito.app.feature_recipe.domain.usecase.CreateRecipeUseCase
import com.lievito.app.feature_recipe.domain.usecase.DeleteRecipeUseCase
import com.lievito.app.feature_recipe.domain.usecase.GetRecipesUseCase
import com.lievito.app.feature_recipe.domain.usecase.GetTagsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

// TODO: will be removed
@HiltViewModel
class RecipeTestViewModel @Inject constructor(
    getRecipesUseCase: GetRecipesUseCase,
    createRecipeUseCase: CreateRecipeUseCase,
    deleteRecipeUseCase: DeleteRecipeUseCase,
    getTagsUseCase: GetTagsUseCase
) : ViewModel() {
    val useCases = RecipeTestUseCases(
        getRecipesUseCase = getRecipesUseCase,
        createRecipeUseCase = createRecipeUseCase,
        deleteRecipeUseCase = deleteRecipeUseCase,
        getTagsUseCase = getTagsUseCase
    )
}
