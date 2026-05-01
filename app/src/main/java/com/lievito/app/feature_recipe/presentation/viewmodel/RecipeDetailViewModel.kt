package com.lievito.app.feature_recipe.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_recipe.domain.usecase.DeleteRecipeUseCase
import com.lievito.app.feature_recipe.domain.usecase.GetCurrentUserProfileUseCase
import com.lievito.app.feature_recipe.domain.usecase.GetRecipeDetailUseCase
import com.lievito.app.feature_recipe.domain.usecase.GetRecipeRatingUseCase
import com.lievito.app.feature_recipe.domain.usecase.UpsertRecipeRatingUseCase
import com.lievito.app.feature_recipe.presentation.contract.RatingState
import com.lievito.app.feature_recipe.presentation.contract.RecipeDetailEvent
import com.lievito.app.feature_recipe.presentation.contract.RecipeDetailIntent
import com.lievito.app.feature_recipe.presentation.contract.RecipeDetailUiState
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
class RecipeDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getRecipeDetailUseCase: GetRecipeDetailUseCase,
    private val deleteRecipeUseCase: DeleteRecipeUseCase,
    private val getCurrentUserProfileUseCase: GetCurrentUserProfileUseCase,
    private val getRecipeRatingUseCase: GetRecipeRatingUseCase,
    private val upsertRecipeRatingUseCase: UpsertRecipeRatingUseCase
) : ViewModel() {

    private val recipeId: String = checkNotNull(savedStateHandle["recipeId"])

    private val _uiState = MutableStateFlow(RecipeDetailUiState())
    val uiState: StateFlow<RecipeDetailUiState> = _uiState.asStateFlow()

    private val _intent = Channel<RecipeDetailIntent>(Channel.BUFFERED)
    val intent = _intent.receiveAsFlow()

    private var currentUserId: String? = null

    init {
        loadRecipe()
        loadCurrentUser()
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            getCurrentUserProfileUseCase().collect { result ->
                if (result is Resource.Success) {
                    currentUserId = result.data?.userId
                    if (currentUserId != null && !isCurrentUserAuthor) {
                        loadUserRating()
                    }
                }
            }
        }
    }

    val isCurrentUserAuthor: Boolean
        get() = currentUserId != null && _uiState.value.recipe?.author?.userId == currentUserId

    fun onEvent(event: RecipeDetailEvent) {
        when (event) {
            is RecipeDetailEvent.OnBackClick -> {
                viewModelScope.launch {
                    _intent.send(RecipeDetailIntent.NavigateBack)
                }
            }
            is RecipeDetailEvent.OnEditClick -> {
                viewModelScope.launch {
                    _intent.send(RecipeDetailIntent.NavigateToEdit(recipeId))
                }
            }
            is RecipeDetailEvent.OnDeleteClick -> {
                _uiState.update { it.copy(showDeleteConfirmation = true) }
            }
            is RecipeDetailEvent.OnConfirmDelete -> {
                performDelete()
            }
            is RecipeDetailEvent.OnCancelDelete -> {
                _uiState.update { it.copy(showDeleteConfirmation = false) }
            }
            is RecipeDetailEvent.OnShareClick -> {
                _uiState.value.recipe?.let { recipe ->
                    viewModelScope.launch {
                        _intent.send(RecipeDetailIntent.ShareRecipe(recipe))
                    }
                }
            }
            is RecipeDetailEvent.OnImagePageChanged -> {
                _uiState.update { it.copy(currentImageIndex = event.index) }
            }
            is RecipeDetailEvent.OnStepComplete -> {
            }
            is RecipeDetailEvent.OnFavoriteClick -> {
            }
            is RecipeDetailEvent.OnAuthorClick -> {
                viewModelScope.launch {
                    _intent.send(RecipeDetailIntent.NavigateToAuthorProfile)
                }
            }
            is RecipeDetailEvent.OnRatingSelected -> {
                submitRating(event.rating)
            }
        }
    }

    private fun submitRating(rating: Int) {
        val userId = currentUserId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(ratingState = RatingState.Loading) }
            upsertRecipeRatingUseCase(recipeId, userId, rating).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        _uiState.update { it.copy(ratingState = RatingState.Rated(rating)) }
                        loadRecipe()
                    }
                    is Resource.Error -> {
                        _uiState.update { it.copy(ratingState = RatingState.Error(result.message ?: "Failed to save rating")) }
                    }
                    is Resource.Loading -> {}
                }
            }
        }
    }

    private fun loadUserRating() {
        val userId = currentUserId ?: return
        viewModelScope.launch {
            getRecipeRatingUseCase(recipeId, userId).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        val rating = result.data
                        _uiState.update {
                            it.copy(ratingState = if (rating != null) RatingState.Rated(rating) else RatingState.NotRated)
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update { it.copy(ratingState = RatingState.NotRated) }
                    }
                    is Resource.Loading -> {}
                }
            }
        }
    }

    private fun performDelete() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, showDeleteConfirmation = false) }
            deleteRecipeUseCase(recipeId).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        _intent.send(RecipeDetailIntent.DeleteConfirmed)
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(isLoading = false, error = result.message)
                        }
                    }
                    is Resource.Loading -> {}
                }
            }
        }
    }

    private fun loadRecipe() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            getRecipeDetailUseCase(recipeId).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _uiState.update { it.copy(isLoading = true) }
                    }
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                recipe = result.data,
                                isLoading = false,
                                error = null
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
