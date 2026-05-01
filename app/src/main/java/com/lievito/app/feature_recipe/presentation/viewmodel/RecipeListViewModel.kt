package com.lievito.app.feature_recipe.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_recipe.domain.model.RecipeFilters
import com.lievito.app.feature_recipe.domain.usecase.GetCurrentUserProfileUseCase
import com.lievito.app.feature_recipe.domain.usecase.GetRecipesUseCase
import com.lievito.app.feature_recipe.domain.usecase.GetTagsUseCase
import com.lievito.app.feature_recipe.presentation.contract.RecipeListEvent
import com.lievito.app.feature_recipe.presentation.contract.RecipeListIntent
import com.lievito.app.feature_recipe.presentation.contract.RecipeListUiState
import com.lievito.app.feature_recipe.presentation.contract.RecipeSortOrder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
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
    private val getTagsUseCase: GetTagsUseCase,
    private val getCurrentUserProfileUseCase: GetCurrentUserProfileUseCase
) : ViewModel() {

    companion object {
        private const val TAG = "RecipeListViewModel"
    }

    private val _uiState = MutableStateFlow(RecipeListUiState())
    val uiState: StateFlow<RecipeListUiState> = _uiState.asStateFlow()

    private val _intent = Channel<RecipeListIntent>(Channel.BUFFERED)
    val intent = _intent.receiveAsFlow()

    private var nextCursor: String? = null
    private var currentUserId: String? = null
    private var searchJob: Job? = null

    init {
        loadCurrentUser()
        loadRecipes()
        loadTags()
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            getCurrentUserProfileUseCase().collect { result ->
                if (result is Resource.Success) {
                    currentUserId = result.data?.userId
                    Log.d(TAG, "Current user ID: $currentUserId")
                    _uiState.update { it.copy(currentUserId = currentUserId) }
                }
            }
        }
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
                loadRecipes(isRefresh = true)
            }

            is RecipeListEvent.OnLoadMore -> {
                loadMoreRecipes()
            }

            is RecipeListEvent.OnSearchQueryChange -> {
                searchJob?.cancel()
                searchJob = viewModelScope.launch {
                    delay(300) // Debounce search
                    updateFilters(_uiState.value.filters.copy(searchQuery = event.query))
                }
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

            is RecipeListEvent.OnRecipeTypeToggle -> {
                updateFilters(_uiState.value.filters.copy(recipeType = event.recipeType))
            }

            is RecipeListEvent.OnSortOrderChange -> {
                val sortedRecipes = sortRecipes(_uiState.value.recipes, event.sortOrder)
                _uiState.update {
                    it.copy(sortOrder = event.sortOrder, recipes = sortedRecipes)
                }
            }
        }
    }

    fun isCurrentUserAuthor(authorId: String?): Boolean {
        return authorId != null && authorId == currentUserId
    }

    private fun loadRecipes(isRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !isRefresh,
                    isRefreshing = isRefresh,
                    error = null
                )
            }

            getRecipesUseCase(_uiState.value.filters).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        // Already handled above
                    }

                    is Resource.Success -> {
                        nextCursor = result.data.nextCursor
                        val sortedRecipes = sortRecipes(result.data.recipes, _uiState.value.sortOrder)
                        _uiState.update {
                            it.copy(
                                recipes = sortedRecipes,
                                isLoading = false,
                                isRefreshing = false,
                                hasMore = result.data.hasMore,
                                error = null
                            )
                        }
                    }

                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isRefreshing = false,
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

    private fun sortRecipes(recipes: List<com.lievito.app.feature_recipe.domain.model.Recipe>, sortOrder: RecipeSortOrder): List<com.lievito.app.feature_recipe.domain.model.Recipe> {
        return when (sortOrder) {
            RecipeSortOrder.NEWEST -> recipes.sortedByDescending { it.createdAt }
            RecipeSortOrder.POPULAR -> recipes.sortedByDescending { it.rating ?: 0f }
        }
    }
}
