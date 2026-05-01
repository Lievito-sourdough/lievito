package com.lievito.app.feature_starters.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.feature_starters.domain.model.Feeding
import com.lievito.app.feature_starters.domain.usecase.GetFeedingsCountUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class FeedingHistoryUiState(
    val feedings: List<Feeding> = emptyList(),
    val isLoading: Boolean = true,
)

@HiltViewModel
class FeedingHistoryViewModel @Inject constructor(
    private val getFeedingsCountUseCase: GetFeedingsCountUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeedingHistoryUiState())
    val uiState: StateFlow<FeedingHistoryUiState> = _uiState.asStateFlow()

    init {
        val starterId = savedStateHandle.get<String>("starterId")
        if (starterId != null) {
            loadFeedings(starterId)
        }
    }

    private fun loadFeedings(starterId: String) {
        viewModelScope.launch {
            getFeedingsCountUseCase(starterId).collect { feedings ->
                _uiState.update {
                    it.copy(
                        feedings = feedings.sortedByDescending { f -> f.feedingTime },
                        isLoading = false
                    )
                }
            }
        }
    }
}

