package com.lievito.app.feature_starters.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lievito.app.feature_starters.data.local.entity.StarterEntity
import com.lievito.app.feature_starters.domain.model.Starter
import com.lievito.app.feature_starters.domain.usecase.GetStartersUseCase
import com.lievito.app.feature_starters.data.local.dao.StarterDao
import com.lievito.app.feature_starters.domain.model.feedProgress
import com.lievito.app.feature_starters.domain.model.formatRemainingTime
import com.lievito.app.feature_starters.domain.usecase.UpsertStarterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch


data class StartersUiState(
    val starters: List<Starter> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentTime: Long = System.currentTimeMillis(),
    val showCreateStarterDialog: Boolean = false

)


@HiltViewModel
class StartersViewModel @Inject constructor(
    private val getStartersUseCase: GetStartersUseCase,
    private val upsertStarterUseCase: UpsertStarterUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(StartersUiState())
    val uiState: StateFlow<StartersUiState> = _uiState.asStateFlow()


    init {
        loadStarters()
        startFeedingTimer()
    }

    private fun loadStarters(){
        viewModelScope.launch {
            getStartersUseCase().collect { starters ->
                _uiState.value = _uiState.value.copy(starters = starters)
            }
        }
    }

    private fun startFeedingTimer(){
        viewModelScope.launch {
            while(isActive){
                _uiState.update {it.copy(currentTime = System.currentTimeMillis())}
                delay(60_000)
            }
        }
    }

    fun setCreateStarterDialog(show: Boolean){
        _uiState.update {it.copy(showCreateStarterDialog = show)}
    }
}





