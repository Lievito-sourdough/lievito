package com.lievito.app.feature_profile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.feature_profile.domain.usecase.SearchProfilesUseCase
import com.lievito.app.feature_profile.presentation.contract.SearchProfilesEvent
import com.lievito.app.feature_profile.presentation.contract.SearchProfilesIntent
import com.lievito.app.feature_profile.presentation.contract.SearchProfilesUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class SearchProfilesViewModel @Inject constructor(
    private val searchProfilesUseCase: SearchProfilesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchProfilesUiState())
    val uiState: StateFlow<SearchProfilesUiState> = _uiState.asStateFlow()

    private val _intent = Channel<SearchProfilesIntent>(Channel.BUFFERED)
    val intent = _intent.receiveAsFlow()

    private val _queryFlow = MutableStateFlow("")
    private var currentOffset = 0L
    private val LIMIT = 20L

    init {
        _queryFlow
            .debounce(500)
            .distinctUntilChanged()
            .onEach { query ->
                if (query.isNotEmpty()) {
                    currentOffset = 0
                    performSearch(query, isLoadMore = false)
                } else {
                    _uiState.update { it.copy(results = emptyList(), isLoading = false, canLoadMore = false) }
                }
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: SearchProfilesEvent) {
        when (event) {
            is SearchProfilesEvent.OnQueryChange -> {
                _uiState.update { it.copy(query = event.query) }
                _queryFlow.value = event.query
            }
            is SearchProfilesEvent.OnLoadMore -> {
                if (!_uiState.value.isLoadingMore && _uiState.value.canLoadMore) {
                    performSearch(_uiState.value.query, isLoadMore = true)
                }
            }
            is SearchProfilesEvent.OnUserClick -> {
                viewModelScope.launch {
                    _intent.send(SearchProfilesIntent.NavigateToProfile(event.userId))
                }
            }
            is SearchProfilesEvent.OnBackClick -> {
                viewModelScope.launch {
                    _intent.send(SearchProfilesIntent.NavigateBack)
                }
            }
        }
    }

    private fun performSearch(query: String, isLoadMore: Boolean) {
        viewModelScope.launch {
            if (isLoadMore) {
                _uiState.update { it.copy(isLoadingMore = true, error = null) }
            } else {
                _uiState.update { it.copy(isLoading = true, results = emptyList(), error = null, canLoadMore = true) }
            }

            try {
                val results = searchProfilesUseCase(query, LIMIT, currentOffset)
                
                _uiState.update { state ->
                    val updatedResults = if (isLoadMore) state.results + results else results
                    state.copy(
                        results = updatedResults,
                        isLoading = false,
                        isLoadingMore = false,
                        canLoadMore = results.size.toLong() >= LIMIT
                    )
                }
                currentOffset += results.size
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, isLoadingMore = false, error = e.localizedMessage) }
            }
        }
    }
}
