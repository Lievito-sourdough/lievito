package com.lievito.app.feature_recipe.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_recipe.domain.model.RecipeFilters
import com.lievito.app.feature_recipe.domain.usecase.GetRecipesUseCase
import com.lievito.app.feature_recipe.domain.usecase.GetTagsUseCase
import com.lievito.app.feature_recipe.presentation.contract.RecipeListEvent
import com.lievito.app.feature_recipe.presentation.contract.RecipeListIntent
import com.lievito.app.feature_recipe.presentation.contract.RecipeListUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecipeListViewModel @Inject constructor(
    private val getRecipesUseCase: GetRecipesUseCase,
    private val getTagsUseCase: GetTagsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecipeListUiState())
    val uiState: StateFlow<RecipeListUiState> = _uiState.asStateFlow()

    private val _intent = Channel<RecipeListIntent>(Channel.BUFFERED)
    val intent = _intent.receiveAsFlow()

    private var nextCursor: String? = null

    init {
        loadRecipes()
        loadTags()
    }

    fun onEvent(event: RecipeListEvent) {
        when (event) {
            is RecipeListEvent.OnRecipeClick -> {
                viewModelScope.launch {
                    _intent.send(RecipeListIntent.NavigateToDetail(event.recipeId))
                }
            }

            is RecipeListEvent.OnCreateClick -> {
                viewModelScope.launch {
                    _intent.send(RecipeListIntent.NavigateToCreate)
                }
            }

            is RecipeListEvent.OnRefresh -> {
                nextCursor = null
                loadRecipes()
            }

            is RecipeListEvent.OnLoadMore -> {
                loadMoreRecipes()
            }

            is RecipeListEvent.OnSearchQueryChange -> {
                updateFilters(_uiState.value.filters.copy(searchQuery = event.query))
            }

            is RecipeListEvent.OnTagToggle -> {
                val currentTags = _uiState.value.filters.tags.toMutableList()
                if (currentTags.contains(event.tagId)) {
                    currentTags.remove(event.tagId)
                } else {
                    currentTags.add(event.tagId)
                }
                updateFilters(_uiState.value.filters.copy(tags = currentTags))
            }

            is RecipeListEvent.OnClearFilters -> {
                nextCursor = null
                updateFilters(RecipeFilters())
            }

            is RecipeListEvent.OnOfficialFilterToggle -> {
                updateFilters(_uiState.value.filters.copy(isOfficial = event.isOfficial))
            }
        }
    }

    private fun loadRecipes() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            getRecipesUseCase(_uiState.value.filters).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _uiState.update { it.copy(isLoading = true) }
                    }

                    is Resource.Success -> {
                        nextCursor = result.data.nextCursor
                        _uiState.update {
                            it.copy(
                                recipes = result.data.recipes,
                                isLoading = false,
                                hasMore = result.data.hasMore,
                                error = null
                            )
                        }
                    }

                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = result.message
                            )
                        }
                    }
                }
            }
        }
    }

    private fun loadMoreRecipes() {
        val currentState = _uiState.value
        if (currentState.isLoadingMore || !currentState.hasMore) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }

            val filtersWithCursor = currentState.filters.copy(cursor = nextCursor)
            getRecipesUseCase(filtersWithCursor).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        nextCursor = result.data.nextCursor
                        _uiState.update {
                            it.copy(
                                recipes = it.recipes + result.data.recipes,
                                isLoadingMore = false,
                                hasMore = result.data.hasMore
                            )
                        }
                    }

                    is Resource.Error -> {
                        _uiState.update { it.copy(isLoadingMore = false) }
                    }

                    is Resource.Loading -> {}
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

    private fun updateFilters(filters: RecipeFilters) {
        nextCursor = null
        _uiState.update { it.copy(filters = filters) }
        loadRecipes()
    }
}
