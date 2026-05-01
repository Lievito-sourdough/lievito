package com.lievito.app.feature_starters.presentation.viewmodels

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.feature_starters.domain.model.Starter
import com.lievito.app.feature_starters.domain.usecase.GetStarterByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import androidx.lifecycle.SavedStateHandle
import com.lievito.app.feature_starters.data.local.entity.toEntity
import com.lievito.app.feature_starters.domain.usecase.UpsertStarterUseCase
import com.lievito.app.feature_starters.domain.usecase.GetFeedingsCountUseCase
import com.lievito.app.feature_starters.domain.usecase.UpsertFeedingUseCase
import androidx.compose.runtime.getValue
import androidx.core.app.NotificationManagerCompat
import com.lievito.app.feature_starters.domain.model.Feeding
import com.lievito.app.feature_starters.domain.usecase.DeleteStarterUseCase
import kotlinx.coroutines.flow.update
import kotlin.Unit

data class DetailsUiState(
    val starter: Starter? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val showFeedDialog: Boolean = false,
    val showDeleteDialog: Boolean = false,
    val feedings: List<Feeding> = emptyList(),
    val feedRatio: String = "",
    val isCustomRatio: Boolean = false,
)

@HiltViewModel
class DetailsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getStarterByIdUseCase: GetStarterByIdUseCase,
    private val upsertStarterUseCase: UpsertStarterUseCase,
    private val getFeedingsCountUseCase: GetFeedingsCountUseCase,
    private val upsertFeedingUseCase: UpsertFeedingUseCase,
    private val deleteStarterUseCase: DeleteStarterUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel(){
    private val _uiState = MutableStateFlow(DetailsUiState())
    val uiState: StateFlow<DetailsUiState> = _uiState.asStateFlow()
    private val presetRatios = listOf("1:1:1", "1:2:2", "1:5:5")

    init {
        val starterId = savedStateHandle.get<String>("starterId")
        if (starterId != null) {
            loadStarter(starterId)
            loadFeedings(starterId)
        }
    }

    private fun loadStarter(id: String){
        viewModelScope.launch{
            _uiState.value = _uiState.value.copy(isLoading = true)
            getStarterByIdUseCase(id).collect {starter ->
                _uiState.value = _uiState.value.copy(
                    starter = starter,
                    isLoading = false,
                    feedRatio = starter?.defaultRatio ?: "",
                    isCustomRatio = !presetRatios.contains(starter?.defaultRatio)
                )
            }
        }
    }

    private fun loadFeedings(starterId: String){
        viewModelScope.launch{
            getFeedingsCountUseCase(starterId).collect { feedings ->
                _uiState.update {it.copy(feedings = feedings)}
            }
        }
    }

    fun saveNote(note: String){
        viewModelScope.launch{
            val updated = _uiState.value.starter?.copy(note = note) ?: return@launch
            upsertStarterUseCase(updated.toEntity())
        }
    }

    fun setShowFeedDialog(show: Boolean) {
        _uiState.update { it.copy(showFeedDialog = show) }
    }

    fun setFeedingRatio(feedRatio: String){
        val isCustom = feedRatio == "Custom" || !presetRatios.contains(feedRatio)
        _uiState.update { it.copy(
            feedRatio = if (feedRatio == "Custom") "" else feedRatio,
            isCustomRatio = isCustom
        )}
    }


    fun feedStarter(){
        viewModelScope.launch {
            val starter = _uiState.value.starter ?: return@launch

            val feeding = Feeding(
                id = java.util.UUID.randomUUID().toString(),
                starterId = starter.id,
                feedingTime = System.currentTimeMillis(),
                feedingRatio = _uiState.value.feedRatio,
            )
            upsertFeedingUseCase(feeding)
            val updatedStarter = starter.copy(
                lastTimeFed = feeding.feedingTime,
                status = if(starter.status == "Dormant") "Active" else starter.status,
                feedInterval = if(starter.status == "Dormant") 24 else starter.feedInterval
            )
            upsertStarterUseCase(updatedStarter.toEntity())

            _uiState.update { it.copy(showFeedDialog = false) }

            NotificationManagerCompat.from(context)
                .cancel(starter.id.hashCode())
        }
    }

    fun setImage(uri: String?) {
        viewModelScope.launch {
            val updated = _uiState.value.starter?.copy(imageUrl = uri) ?: return@launch
            upsertStarterUseCase(updated.toEntity())
        }
    }

    fun setShowDeleteDialog(show: Boolean){
        _uiState.update { it.copy(showDeleteDialog = show) }
    }
    fun deleteStarter(){
        viewModelScope.launch {
            val starterId = _uiState.value.starter?.id ?: return@launch
            deleteStarterUseCase(starterId)
        }
    }
}
