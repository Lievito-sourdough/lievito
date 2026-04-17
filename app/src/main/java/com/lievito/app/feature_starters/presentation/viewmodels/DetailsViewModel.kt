package com.lievito.app.feature_starters.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.feature_starters.domain.model.Starter
import com.lievito.app.feature_starters.domain.usecase.GetStarterByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import androidx.lifecycle.SavedStateHandle
import com.lievito.app.feature_starters.data.local.entity.toEntity
import com.lievito.app.feature_starters.domain.usecase.UpsertStarterUseCase

data class DetailsUiState(
    val starter: Starter? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class DetailsViewModel @Inject constructor(
    private val getStarterByIdUseCase: GetStarterByIdUseCase,
    private val upsertStarterUseCase: UpsertStarterUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel(){
    private val _uiState = MutableStateFlow(DetailsUiState())
    val uiState: StateFlow<DetailsUiState> = _uiState.asStateFlow()

    init {
        val starterId = savedStateHandle.get<String>("starterId")
        if (starterId != null) {
            loadStarter(starterId)
        }
    }

    private fun loadStarter(id: String){
        viewModelScope.launch{
            _uiState.value = _uiState.value.copy(isLoading = true)
            getStarterByIdUseCase(id).collect {starter ->
                _uiState.value = _uiState.value.copy(
                    starter = starter,
                    isLoading = false
                )
            }
        }
    }

    private fun saveNote(note: String){
        viewModelScope.launch{
            val updated = _uiState.value.starter?.copy(note = note) ?: return@launch
            upsertStarterUseCase(updated.toEntity())
        }
    }
}
