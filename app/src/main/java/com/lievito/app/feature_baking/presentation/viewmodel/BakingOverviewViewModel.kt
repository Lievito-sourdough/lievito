package com.lievito.app.feature_baking.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_baking.domain.model.Baking
import com.lievito.app.feature_baking.domain.usecase.ReadBakingUseCase
import com.lievito.app.feature_baking.presentation.contract.BakingOverviewEvent
import com.lievito.app.feature_baking.presentation.contract.BakingOverviewUiState
import com.lievito.app.feature_recipe.domain.usecase.GetRecipeDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Viewmodel for the baking overview screen.
 */
@HiltViewModel
class BakingOverviewViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getRecipeDetailUseCase: GetRecipeDetailUseCase,
    private val readBakingUseCase: ReadBakingUseCase
) : ViewModel() {

    private val bakingId: String = checkNotNull(savedStateHandle["bakingId"])

    private val _uiState = MutableStateFlow(BakingOverviewUiState())
    val uiState: StateFlow<BakingOverviewUiState> = _uiState.asStateFlow()

    init {
        loadRecipe()
    }

    fun onEvent(event: BakingOverviewEvent) {
        when (event) {
            is BakingOverviewEvent.OnImagePageChanged -> {
                _uiState.update { it.copy(currentImageIndex = event.index) }
            }
        }
    }

    private fun loadRecipe() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = false, error = null) }

            val baking: Baking? = try {
                readBakingUseCase(bakingId).first()
            } catch (_: Exception) {
                null
            }

            val recipeId = baking?.recipeId ?: bakingId.removePrefix("new:")

            getRecipeDetailUseCase(recipeId).collect { result ->
                when (result) {
                    is Resource.Loading -> {}
                    is Resource.Success -> {
                        val recipe = result.data
                        val portions = baking?.portions ?: recipe?.baseYield?.toFloat() ?: 1f
                        val ratio = if (recipe != null && recipe.baseYield > 0) {
                            portions / recipe.baseYield
                        } else 1f
                        val scaledIngredients = recipe?.ingredients?.map { ing ->
                            if (ing.isFlexible) ing
                            else ing.copy(
                                grams = ing.grams?.let { it * ratio },
                                milliliters = ing.milliliters?.let { it * ratio }
                            )
                        } ?: emptyList()

                        _uiState.update {
                            it.copy(
                                recipe = recipe,
                                scaledIngredients = scaledIngredients,
                                isLoading = false
                            )
                        }
                    }

                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(isLoading = false, error = result.message)
                        }
                    }
                }
            }
        }
    }
}
