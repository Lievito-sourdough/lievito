package com.lievito.app.feature_baking.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_baking.domain.model.Baking
import com.lievito.app.feature_baking.domain.usecase.GetRecipeForBakingUseCase
import com.lievito.app.feature_baking.domain.usecase.ReadBakingUseCase
import com.lievito.app.feature_baking.domain.usecase.UpsertBakingUseCase
import com.lievito.app.feature_baking.presentation.contract.BakingSessionEvent
import com.lievito.app.feature_baking.presentation.contract.BakingSessionIntent
import com.lievito.app.feature_baking.presentation.contract.BakingSessionUiState
import com.lievito.app.feature_baking.presentation.timer.BakingTimerManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Viewmodel for the baking session
 */
@HiltViewModel
class BakingSessionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getRecipeForBakingUseCase: GetRecipeForBakingUseCase,
    private val readBakingUseCase: ReadBakingUseCase,
    private val upsertBakingUseCase: UpsertBakingUseCase,
    private val timerManager: BakingTimerManager
) : ViewModel() {

    private val rawBakingId: String = checkNotNull(savedStateHandle["bakingId"])
    private val isNew: Boolean = rawBakingId.startsWith("new:")
    private val bakingId: String =
        if (isNew) java.util.UUID.randomUUID().toString() else rawBakingId
    private val targetRecipeId: String =
        if (isNew) rawBakingId.removePrefix("new:") else rawBakingId

    private val _uiState = MutableStateFlow(BakingSessionUiState())
    val uiState: StateFlow<BakingSessionUiState> = _uiState.asStateFlow()

    private val _intent = Channel<BakingSessionIntent>(Channel.BUFFERED)
    val intent = _intent.receiveAsFlow()

    init {
        timerManager.setScope(viewModelScope)
        timerManager.setOnTimerComplete { }
        loadSession()

        viewModelScope.launch {
            timerManager.timerState.collect { timerState ->
                _uiState.update {
                    it.copy(
                        timerSeconds = timerState.seconds,
                        timerInitialSeconds = timerState.initialSeconds,
                        isTimerRunning = timerState.isRunning
                    )
                }
            }
        }
    }

    private fun loadSession() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            readBakingUseCase(bakingId).collect { baking ->
                val actualRecipeId = baking?.recipeId ?: targetRecipeId
                getRecipeForBakingUseCase(actualRecipeId).collect { result ->
                    when (result) {
                        is Resource.Success -> {
                            _uiState.update { it.copy(isLoading = false) }
                            val bakingOrDefault = baking ?: Baking(
                                id = bakingId,
                                recipeId = actualRecipeId,
                                portions = result.data?.baseYield?.toFloat() ?: 1f,
                                starterId = null
                            )
                            _uiState.update {
                                it.copy(
                                    recipe = result.data,
                                    baking = bakingOrDefault,
                                    currentStepIndex = bakingOrDefault.currentStepIndex,
                                    completedSteps = bakingOrDefault.completedSteps,
                                    isCompleted = bakingOrDefault.isCompleted
                                )
                            }
                            timerManager.restoreFromTimestamp(
                                bakingOrDefault.timerEndTimestamp,
                                bakingOrDefault.timerStepIndex,
                                bakingOrDefault.timerInitialSeconds
                            )
                        }

                        is Resource.Error -> {
                            _uiState.update { it.copy(isLoading = false, error = result.message) }
                        }

                        is Resource.Loading -> {}
                    }
                }
            }
        }
    }

    fun onAppResume() {
        val baking = _uiState.value.baking ?: return
        timerManager.restoreFromTimestamp(
            baking.timerEndTimestamp,
            baking.timerStepIndex,
            baking.timerInitialSeconds
        )
        timerManager.syncToStep(_uiState.value.currentStepIndex)
    }

    fun onEvent(event: BakingSessionEvent) {
        when (event) {
            is BakingSessionEvent.OnStartTimer -> startTimer(event.seconds)
            is BakingSessionEvent.OnPauseTimer -> timerManager.pause()
            is BakingSessionEvent.OnResumeTimer -> timerManager.resume()
            is BakingSessionEvent.OnResetTimer -> {
                timerManager.reset()
                updateBakingTimer(null, null, null)
                syncTimerToUi()
            }

            is BakingSessionEvent.OnNextStep -> nextStep()
            is BakingSessionEvent.OnPreviousStep -> previousStep()
            is BakingSessionEvent.OnCompleteBaking -> completeBaking()
            is BakingSessionEvent.OnCompleteStarter -> completeStarter()
            is BakingSessionEvent.OnViewOverview -> {
                viewModelScope.launch { _intent.send(BakingSessionIntent.ShowOverview) }
            }

            is BakingSessionEvent.OnToggleStepComplete -> toggleStepComplete()
            is BakingSessionEvent.OnPortionsChanged -> updatePortions(event.portions)
            is BakingSessionEvent.OnTimerTick,
            is BakingSessionEvent.OnTimerComplete -> {
            }
        }
    }

    private fun startTimer(seconds: Int) {
        val state = _uiState.value
        val stepName = state.currentStep?.title ?: "Step ${state.currentStepIndex + 1}"
        val recipeName = state.recipe?.name ?: "Recipe"
        val stepIndex = state.currentStepIndex

        timerManager.start(seconds, stepIndex, recipeName, stepName)
        val endTimestamp = System.currentTimeMillis() + seconds * 1000L
        updateBakingTimer(endTimestamp, stepIndex, seconds)
        syncTimerToUi()
    }

    private fun syncTimerToUi() {
        val timerState = timerManager.timerState.value
        _uiState.update {
            it.copy(
                timerSeconds = timerState.seconds,
                timerInitialSeconds = timerState.initialSeconds,
                isTimerRunning = timerState.isRunning
            )
        }
    }

    private fun nextStep() {
        val state = _uiState.value
        if (state.currentStepIndex >= state.totalSteps - 1) return
        val nextIndex = state.currentStepIndex + 1

        if (state.baking?.timerStepIndex == state.currentStepIndex) {
            timerManager.cancelNotification()
            timerManager.reset()
        }

        val newCompletedSteps = state.completedSteps + state.currentStepIndex
        _uiState.update {
            it.copy(
                currentStepIndex = nextIndex,
                completedSteps = newCompletedSteps,
                baking = it.baking?.copy(
                    currentStepIndex = nextIndex,
                    completedSteps = newCompletedSteps
                )
            )
        }
        persistAndSyncTimer(nextIndex)
    }

    private fun previousStep() {
        val state = _uiState.value
        if (state.currentStepIndex <= 0) return
        val prevIndex = state.currentStepIndex - 1

        if (state.baking?.timerStepIndex == state.currentStepIndex) {
            timerManager.cancelNotification()
            timerManager.reset()
        }

        _uiState.update {
            it.copy(
                currentStepIndex = prevIndex,
                baking = it.baking?.copy(currentStepIndex = prevIndex)
            )
        }
        persistAndSyncTimer(prevIndex)
    }

    private fun persistAndSyncTimer(stepIndex: Int) {
        val timerState = timerManager.timerState.value
        _uiState.value.baking ?: return
        val isTimerForThisStep = timerState.stepIndex == stepIndex

        _uiState.update {
            it.copy(
                timerSeconds = if (isTimerForThisStep) timerState.seconds else null,
                timerInitialSeconds = if (isTimerForThisStep) timerState.initialSeconds else 0,
                isTimerRunning = if (isTimerForThisStep) timerState.isRunning else false,
                baking = it.baking?.copy(
                    timerEndTimestamp = if (!isTimerForThisStep) null else timerState.endTimestamp,
                    timerStepIndex = if (!isTimerForThisStep) null else stepIndex,
                    timerInitialSeconds = if (!isTimerForThisStep) null else timerState.initialSeconds
                )
            )
        }
        viewModelScope.launch { persistBaking() }
    }

    private fun updateBakingTimer(
        endTimestamp: Long?,
        stepIndex: Int?,
        initialSeconds: Int? = null
    ) {
        _uiState.update {
            it.copy(
                baking = it.baking?.copy(
                    timerEndTimestamp = endTimestamp,
                    timerStepIndex = stepIndex,
                    timerInitialSeconds = initialSeconds
                )
            )
        }
        viewModelScope.launch { persistBaking() }
    }

    private fun toggleStepComplete() {
        val state = _uiState.value
        val newCompletedSteps = if (state.isStepCompleted) {
            state.completedSteps - state.currentStepIndex
        } else {
            state.completedSteps + state.currentStepIndex
        }
        _uiState.update {
            it.copy(
                completedSteps = newCompletedSteps,
                baking = it.baking?.copy(completedSteps = newCompletedSteps)
            )
        }
        viewModelScope.launch { persistBaking() }
    }

    private fun completeBaking() {
        val state = _uiState.value
        val newCompletedSteps = state.completedSteps + state.currentStepIndex
        _uiState.update {
            it.copy(
                completedSteps = newCompletedSteps,
                isCompleted = true,
                baking = it.baking?.copy(completedSteps = newCompletedSteps, isCompleted = true)
            )
        }
        viewModelScope.launch {
            persistBaking()
            _intent.send(BakingSessionIntent.NavigateHome)
        }
    }

    private fun completeStarter(){
        val state = _uiState.value
        val newCompletedSteps = state.completedSteps + state.currentStepIndex
        _uiState.update {
            it.copy(
                completedSteps = newCompletedSteps,
                isCompleted = true,
                baking = it.baking?.copy(completedSteps = newCompletedSteps, isCompleted = true)
            )
        }
        viewModelScope.launch {
            persistBaking()
            _intent.send(BakingSessionIntent.NavigateToCreateStarter(targetRecipeId))
        }
    }

    private fun updatePortions(portions: Float) {
        if (portions <= 0) return
        _uiState.update { it.copy(baking = it.baking?.copy(portions = portions)) }
        viewModelScope.launch { persistBaking() }
    }

    private suspend fun persistBaking() {
        val baking = _uiState.value.baking ?: return
        upsertBakingUseCase(baking).collect {}
    }
}
