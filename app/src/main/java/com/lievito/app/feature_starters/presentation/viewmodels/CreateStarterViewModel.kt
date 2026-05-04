package com.lievito.app.feature_starters.presentation.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import com.lievito.app.core.domain.model.Resource
import androidx.lifecycle.viewModelScope
import com.lievito.app.feature_recipe.domain.usecase.GetRecipeDetailUseCase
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
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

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
    val reminderHour: Int? = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
    val reminderMinute: Int? = Calendar.getInstance().get(Calendar.MINUTE),
    val reminderDays: String? = Calendar.getInstance().getDisplayName(
        Calendar.DAY_OF_WEEK, Calendar.LONG, Locale.ENGLISH
    ),
    val isCustomRatio: Boolean = false,
)

sealed class CreateStarterIntent {
    data class NavigateToDetails(val starterId: String) : CreateStarterIntent()
}

@HiltViewModel
class CreateStarterViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val upsertStarterUseCase: UpsertStarterUseCase,
    private val getStarterByIdUseCase: GetStarterByIdUseCase,
    private val getRecipeDetailUseCase: GetRecipeDetailUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(CreateStarterUiState())
    val uiState: StateFlow<CreateStarterUiState> = _uiState.asStateFlow()
    private val _intent = Channel<CreateStarterIntent>()
    val intent = _intent.receiveAsFlow()

    private val presetRatios = listOf("1:1:1", "1:2:2", "1:5:5")

    fun loadFromRecipe(recipeId: String) {
        viewModelScope.launch {
            getRecipeDetailUseCase(recipeId).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        result.data?.let { recipe ->
                            _uiState.update {
                                it.copy(
                                    name = recipe.name,
                                    imageUrl = recipe.images.firstOrNull()?.imageUrl,
                                )
                            }
                        }
                    }

                    else -> {}
                }
            }
        }
    }

    fun setFlourType(flourType: String) {
        _uiState.update { it.copy(flourType = flourType) }
    }

    fun setDefaultRatio(defaultRatio: String) {
        val isCustom = defaultRatio == "Custom" || !presetRatios.contains(defaultRatio)
        _uiState.update {
            it.copy(
                defaultRatio = if (defaultRatio == "Custom") it.defaultRatio else defaultRatio,
                isCustomRatio = isCustom
            )
        }
    }

    fun setStatus(status: String) {
        val feedInterval = when (status) {
            "Active" -> 24
            "Refrigerated" -> 168 // 7 days * 24 hours
            "Dormant" -> 0
            else -> 0
        }
        _uiState.update {
            it.copy(
                status = status,
                feedInterval = feedInterval,
                reminderDays = if (status == "Dormant") "" else it.reminderDays,
                reminderHour = if (status == "Dormant") null else it.reminderHour,
                reminderMinute = if (status == "Dormant") null else it.reminderMinute
            )
        }
    }

    fun setImage(imageUrl: String?) {
        _uiState.update { it.copy(imageUrl = imageUrl) }
    }

    fun setNotificationTime(hour: Int, minute: Int) {
        _uiState.update {
            it.copy(
                reminderHour = hour,
                reminderMinute = minute,
            )
        }
    }

    fun loadStarter(id: String) {
        viewModelScope.launch {
            getStarterByIdUseCase(id).collect { starter ->
                starter?.let {
                    _uiState.update { state ->
                        state.copy(
                            existingStarterId = it.id,
                            flourType = it.flourType,
                            defaultRatio = it.defaultRatio,
                            isCustomRatio = !presetRatios.contains(it.defaultRatio),
                            status = it.status,
                            feedInterval = it.feedInterval,
                            name = it.name,
                            imageUrl = it.imageUrl,
                            note = it.note,
                            reminderHour = it.reminderHour,
                            reminderMinute = it.reminderMinute,
                            reminderDays = it.reminderDays,
                        )
                    }
                }
            }
        }
    }

    fun setReminderDay(day: String) {
        _uiState.update { it.copy(reminderDays = day) }
    }

    fun createStarter(name: String, imageUri: String?, note: String) {
        viewModelScope.launch {
            val id = _uiState.value.existingStarterId ?: UUID.randomUUID().toString()
            val starterName = name.ifEmpty { "New Starter" }
            val starter = Starter(
                id = id,
                name = starterName,
                imageUrl = imageUri,
                lastTimeFed = null,
                feedInterval = _uiState.value.feedInterval,
                flourType = _uiState.value.flourType,
                defaultRatio = _uiState.value.defaultRatio,
                status = _uiState.value.status,
                note = note,
                reminderHour = uiState.value.reminderHour,
                reminderMinute = uiState.value.reminderMinute,
                reminderDays = _uiState.value.reminderDays,
            )
            upsertStarterUseCase(starter.toEntity())

            val hour = _uiState.value.reminderHour
            val minute = _uiState.value.reminderMinute
            if (hour != null && minute != null) {
                scheduleStarterReminder(
                    context = context,
                    starterId = id,
                    starterName = starterName,
                    hour = hour,
                    minute = minute,
                    reminderDays = _uiState.value.reminderDays,
                )
            }
            _intent.send(CreateStarterIntent.NavigateToDetails(id))
        }
    }


}