package com.lievito.app.core.debug.presentation.screens

import androidx.lifecycle.ViewModel
import com.lievito.app.feature_recipe.domain.usecase.GetRecipeDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

// TODO: will be removed
@HiltViewModel
class RecipeDetailViewModel @Inject constructor(
    getRecipeDetailUseCase: GetRecipeDetailUseCase
) : ViewModel() {
    val getRecipeDetailUseCase = getRecipeDetailUseCase
}
