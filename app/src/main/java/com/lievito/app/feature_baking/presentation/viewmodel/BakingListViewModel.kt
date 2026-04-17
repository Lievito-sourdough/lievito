package com.lievito.app.feature_baking.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_baking.domain.model.Baking
import com.lievito.app.feature_baking.domain.usecase.DeleteBakingUseCase
import com.lievito.app.feature_baking.domain.usecase.ReadAllBakingsUseCase
import com.lievito.app.feature_baking.presentation.contract.BakingFilter
import com.lievito.app.feature_baking.presentation.contract.BakingListEvent
import com.lievito.app.feature_baking.presentation.contract.BakingListIntent
import com.lievito.app.feature_recipe.domain.usecase.GetRecipeDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BakingListUiState(
    val bakings: List<Baking> = emptyList(),
    val recipeNames: Map<String, String> = emptyMap(),
    val filter: BakingFilter = BakingFilter.ALL,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class BakingListViewModel @Inject constructor(
    private val readAllBakingsUseCase: ReadAllBakingsUseCase,
    private val deleteBakingUseCase: DeleteBakingUseCase,
    private val getRecipeDetailUseCase: GetRecipeDetailUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(BakingListUiState())
    val uiState: StateFlow<BakingListUiState> = _uiState.asStateFlow()

    private val _intent = Channel<BakingListIntent>(Channel.BUFFERED)
    val intent = _intent.receiveAsFlow()

    init {
        loadBakings()
    }

    fun onEvent(event: BakingListEvent) {
        when (event) {
            is BakingListEvent.Refresh -> loadBakings()
            is BakingListEvent.OnFilterChanged -> {
                _uiState.update { it.copy(filter = event.filter) }
            }

            is BakingListEvent.OnDeleteBaking -> deleteBaking(event.id)
        }
    }

    private fun loadBakings() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            readAllBakingsUseCase().collect { bakings ->
                _uiState.update { it.copy(bakings = bakings, isLoading = false) }
                bakings.mapNotNull { it.recipeId }.distinct().forEach { recipeId ->
                    fetchRecipeName(recipeId)
                }
            }
        }
    }

    private fun fetchRecipeName(recipeId: String) {
        viewModelScope.launch {
            getRecipeDetailUseCase(recipeId).collect { result ->
                if (result is Resource.Success) {
                    _uiState.update {
                        it.copy(
                            recipeNames = it.recipeNames + (recipeId to (result.data?.name
                                ?: "Unknown Recipe"))
                        )
                    }
                }
            }
        }
    }

    private fun deleteBaking(id: String) {
        viewModelScope.launch {
            deleteBakingUseCase(id).collect {}
        }
    }

    fun openBaking(bakingId: String) {
        viewModelScope.launch {
            _intent.send(BakingListIntent.NavigateToSession(bakingId))
        }
    }

    fun startNewBaking(recipeId: String) {
        viewModelScope.launch {
            _intent.send(BakingListIntent.StartNewBaking(recipeId))
        }
    }
}
