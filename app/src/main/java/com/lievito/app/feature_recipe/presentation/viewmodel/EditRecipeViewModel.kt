package com.lievito.app.feature_recipe.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_recipe.domain.model.Ingredient
import com.lievito.app.feature_recipe.domain.model.Recipe
import com.lievito.app.feature_recipe.domain.model.RecipeImage
import com.lievito.app.feature_recipe.domain.model.RecipeStep
import com.lievito.app.feature_recipe.domain.usecase.GetRecipeDetailUseCase
import com.lievito.app.feature_recipe.domain.usecase.GetTagsUseCase
import com.lievito.app.feature_recipe.domain.usecase.UpdateRecipeUseCase
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormEvent
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormIntent
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

@HiltViewModel
class EditRecipeViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getRecipeDetailUseCase: GetRecipeDetailUseCase,
    private val updateRecipeUseCase: UpdateRecipeUseCase,
    private val getTagsUseCase: GetTagsUseCase
) : ViewModel() {

    private val recipeId: String = checkNotNull(savedStateHandle["recipeId"])

    private val _uiState = MutableStateFlow(RecipeFormUiState(recipeId = recipeId, isLoading = true))
    val uiState: StateFlow<RecipeFormUiState> = _uiState.asStateFlow()

    private val _intent = Channel<RecipeFormIntent>(Channel.BUFFERED)
    val intent = _intent.receiveAsFlow()

    private var originalRecipe: Recipe? = null

    init {
        loadRecipe()
        loadTags()
    }

    fun onEvent(event: RecipeFormEvent) {
        when (event) {
            is RecipeFormEvent.OnNameChange -> {
                _uiState.update { it.copy(name = event.name, nameError = null) }
            }
            is RecipeFormEvent.OnDescriptionChange -> {
                _uiState.update { it.copy(description = event.description) }
            }
            is RecipeFormEvent.OnPrepTimeChange -> {
                _uiState.update { it.copy(prepTimeMinutes = event.minutes) }
            }
            is RecipeFormEvent.OnBakeTimeChange -> {
                _uiState.update { it.copy(bakeTimeMinutes = event.minutes) }
            }
            is RecipeFormEvent.OnRestTimeChange -> {
                _uiState.update { it.copy(restTimeMinutes = event.minutes) }
            }
            is RecipeFormEvent.OnYieldChange -> {
                _uiState.update { it.copy(baseYield = event.yield) }
            }
            is RecipeFormEvent.OnIngredientsChange -> {
                _uiState.update { it.copy(ingredients = event.ingredients) }
            }
            is RecipeFormEvent.OnStepsChange -> {
                _uiState.update { it.copy(steps = event.steps) }
            }
            is RecipeFormEvent.OnTagToggle -> {
                val currentTags = _uiState.value.selectedTags.toMutableSet()
                if (currentTags.contains(event.tagId)) {
                    currentTags.remove(event.tagId)
                } else {
                    currentTags.add(event.tagId)
                }
                _uiState.update { it.copy(selectedTags = currentTags) }
            }
            is RecipeFormEvent.OnSave -> {
                saveRecipe()
            }
            is RecipeFormEvent.OnCancel -> {
                viewModelScope.launch {
                    _intent.send(RecipeFormIntent.NavigateBack)
                }
            }
            is RecipeFormEvent.OnAddImage -> {
                // TODO: Handle image picking
            }
            is RecipeFormEvent.OnRemoveImage -> {
                _uiState.update {
                    it.copy(images = it.images.filter { img -> img != event.image })
                }
            }
            is RecipeFormEvent.OnReorderImages -> {
                val images = _uiState.value.images.toMutableList()
                val item = images.removeAt(event.from)
                images.add(event.to, item)
                _uiState.update { it.copy(images = images) }
            }
        }
    }

    private fun saveRecipe() {
        val state = _uiState.value
        val original = originalRecipe
        
        if (state.name.isBlank()) {
            _uiState.update { it.copy(nameError = "Name is required") }
            return
        }

        if (original == null) {
            _uiState.update { it.copy(error = "Recipe not loaded") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }

            val tags = state.availableTags.filter { it.id in state.selectedTags }

            val updatedRecipe = original.copy(
                name = state.name,
                description = state.description.takeIf { it.isNotBlank() },
                images = state.images,
                prepTimeMinutes = state.prepTimeMinutes,
                bakeTimeMinutes = state.bakeTimeMinutes,
                restTimeMinutes = state.restTimeMinutes,
                baseYield = state.baseYield,
                ingredients = state.ingredients,
                steps = state.steps,
                tags = tags,
                updatedAt = Instant.now()
            )

            updateRecipeUseCase(updatedRecipe).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        _intent.send(RecipeFormIntent.SaveSuccess(recipeId))
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(isSaving = false, error = result.message)
                        }
                    }
                    is Resource.Loading -> {}
                }
            }
        }
    }

    private fun loadRecipe() {
        viewModelScope.launch {
            getRecipeDetailUseCase(recipeId).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _uiState.update { it.copy(isLoading = true) }
                    }
                    is Resource.Success -> {
                        result.data?.let { recipe ->
                            originalRecipe = recipe
                            _uiState.update {
                                it.copy(
                                    name = recipe.name,
                                    description = recipe.description ?: "",
                                    images = recipe.images,
                                    prepTimeMinutes = recipe.prepTimeMinutes,
                                    bakeTimeMinutes = recipe.bakeTimeMinutes,
                                    restTimeMinutes = recipe.restTimeMinutes,
                                    baseYield = recipe.baseYield,
                                    ingredients = recipe.ingredients,
                                    steps = recipe.steps,
                                    selectedTags = recipe.tags.map { tag -> tag.id }.toSet(),
                                    isLoading = false
                                )
                            }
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

    private fun loadTags() {
        viewModelScope.launch {
            getTagsUseCase().collect { result ->
                if (result is Resource.Success) {
                    _uiState.update { it.copy(availableTags = result.data) }
                }
            }
        }
    }
}
