package com.lievito.app.feature_starters.presentation.viewmodels

import android.R
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.core.presentation.navigation.Screen
import com.lievito.app.feature_recipe.domain.model.FlourType
import com.lievito.app.feature_starters.data.local.entity.StarterEntity
import com.lievito.app.feature_starters.data.local.entity.toEntity
import com.lievito.app.feature_starters.domain.usecase.UpsertStarterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.lievito.app.feature_starters.domain.model.Starter
import com.lievito.app.feature_starters.domain.usecase.GetStarterByIdUseCase
import java.util.UUID

data class CreateStarterUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val flourType: String = "White",
    val defaultRatio: String = "1:1:1",
    val status: String = "Active",
    val feedInterval: Int = 24,
    val existingStarterId: String? = null,
    val name: String = "",
    val imageUrl: String? = null,
    val note: String = "",
    )

@HiltViewModel
class CreateStarterViewModel @Inject constructor(
    private val upsertStarterUseCase: UpsertStarterUseCase,
    private val getStarterByIdUseCase: GetStarterByIdUseCase
): ViewModel(){
    private val _uiState = MutableStateFlow(CreateStarterUiState())
    val uiState: StateFlow<CreateStarterUiState> = _uiState.asStateFlow()


    fun setFlourType(flourType: String) {
        _uiState.update { it.copy(flourType = flourType) }
    }

    fun setDefaultRatio(defaultRatio: String){
        _uiState.update { it.copy(defaultRatio = defaultRatio) }
    }

    fun setStatus(status: String) {
        val feedInterval = when (status) {
            "Active" -> 24
            "Refrigerated" -> 168 // 7 days * 24 hours
            "Dormant" -> 0
            else -> 0
        }
        _uiState.update { it.copy(status = status, feedInterval = feedInterval) }
    }

    fun setImage(imageUrl: String?) {
        _uiState.update { it.copy(imageUrl = imageUrl) }
        }

    fun setNotificationTime(){

    }

    fun loadStarter(id: String){
        viewModelScope.launch {
            getStarterByIdUseCase(id).collect { starter ->
                starter?.let {
                    _uiState.update { state ->
                        state.copy(
                            existingStarterId = it.id,
                            flourType = it.flourType,
                            defaultRatio = it.defaultRatio,
                            status = it.status,
                            feedInterval = it.feedInterval,
                            name = it.name,
                            imageUrl = it.imageUrl,
                            note = it.note
                        )
                    }
                }
            }
        }
    }

    fun createStarter(name: String, imageUri: String?, note: String){
        viewModelScope.launch {
            val id = _uiState.value.existingStarterId ?: UUID.randomUUID().toString()
            val starter = Starter(
                id = id,
                name = name,
                imageUrl = imageUri,
                lastTimeFed = null,
                feedInterval = _uiState.value.feedInterval,
                flourType = _uiState.value.flourType,
                defaultRatio = _uiState.value.defaultRatio,
                status = _uiState.value.status,
                note = note
            )
            upsertStarterUseCase(starter.toEntity())
        }
    }




}