package com.lievito.app.feature_starters.presentation.viewmodels

import android.content.Context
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
import com.lievito.app.feature_starters.notification.scheduleStarterReminder
import dagger.hilt.android.qualifiers.ApplicationContext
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
    val reminderHour: Int? = null,
    val reminderMinute: Int? = null,
    val reminderDays: Set<String> = emptySet(),
    )

@HiltViewModel
class CreateStarterViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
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

    fun setNotificationTime(hour: Int, minute: Int){
        _uiState.update { it.copy(
            reminderHour = hour,
            reminderMinute = minute,
        )}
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
                            note = it.note,
                            reminderHour = it.reminderHour,
                            reminderMinute = it.reminderMinute,
                            reminderDays = it.reminderDays?.split(",")?.toSet() ?: emptySet()
                        )
                    }
                }
            }
        }
    }

    fun setReminderDays(days: Set<String>) {
        _uiState.update { it.copy(reminderDays = days) }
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
                note = note,
                reminderHour = uiState.value.reminderHour,
                reminderMinute = uiState.value.reminderMinute,
                reminderDays = _uiState.value.reminderDays.joinToString(","),
            )
            upsertStarterUseCase(starter.toEntity())

            val hour = _uiState.value.reminderHour
            val minute = _uiState.value.reminderMinute
            if (hour != null && minute != null) {
                scheduleStarterReminder(
                    context = context,
                    starterId = id,
                    starterName = name,
                    hour = hour,
                    minute = minute,
                    reminderDays = _uiState.value.reminderDays,
                )
            }


        }
    }




}