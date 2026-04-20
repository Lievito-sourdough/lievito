package com.lievito.app.feature_baking.presentation.timer

import android.content.Context
import com.lievito.app.feature_baking.data.notification.BakingTimerWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Data class representing the state of the baking timer.
 */
data class TimerState(
    val seconds: Int? = null,
    val initialSeconds: Int = 0,
    val isRunning: Boolean = false,
    val endTimestamp: Long? = null,
    val stepIndex: Int? = null,
)

/**
 * Singleton class for managing the baking timer.
 */
@Singleton
class BakingTimerManager @Inject constructor(
    @param:ApplicationContext private val appContext: Context,
) {
    private val _timerState = MutableStateFlow(TimerState())
    val timerState: StateFlow<TimerState> = _timerState.asStateFlow()

    private var timerJob: Job? = null
    private var onTimerComplete: (() -> Unit)? = null
    private var scope: CoroutineScope? = null

    fun setScope(scope: CoroutineScope) {
        this.scope = scope
    }

    fun setOnTimerComplete(callback: () -> Unit) {
        this.onTimerComplete = callback
    }

    fun start(seconds: Int, stepIndex: Int, recipeName: String, stepName: String) {
        timerJob?.cancel()
        val endTime = System.currentTimeMillis() + seconds * 1000L
        _timerState.update {
            TimerState(
                seconds = seconds,
                initialSeconds = seconds,
                isRunning = true,
                endTimestamp = endTime,
                stepIndex = stepIndex
            )
        }
        try {
            BakingTimerWorker.schedule(
                context = appContext,
                delayMillis = seconds * 1000L,
                recipeName = recipeName,
                stepName = stepName,
                bakingId = ""
            )
        } catch (_: Exception) {
            // Notification scheduling failed - ignore, timer still works
        }
        startTick()
    }

    private fun startTick() {
        timerJob?.cancel()
        timerJob = scope?.launch {
            while (_timerState.value.isRunning && (_timerState.value.seconds ?: 0) > 0) {
                delay(1000)
                _timerState.update {
                    val newSeconds = (it.seconds ?: 0) - 1
                    if (newSeconds <= 0) {
                        TimerState(
                            seconds = null,
                            initialSeconds = it.initialSeconds,
                            isRunning = false
                        )
                    } else {
                        it.copy(seconds = newSeconds)
                    }
                }
                if ((_timerState.value.seconds ?: 0) <= 0) {
                    _timerState.update {
                        it.copy(
                            seconds = null,
                            isRunning = false,
                            endTimestamp = null,
                            stepIndex = null
                        )
                    }
                    onTimerComplete?.invoke()
                    break
                }
            }
        }
    }

    fun pause() {
        timerJob?.cancel()
        _timerState.update { it.copy(isRunning = false) }
    }

    fun resume() {
        if ((_timerState.value.seconds ?: 0) > 0) {
            _timerState.update { it.copy(isRunning = true) }
            startTick()
        }
    }

    fun reset() {
        timerJob?.cancel()
        try {
            BakingTimerWorker.cancel(appContext)
        } catch (_: Exception) {
            // Ignore
        }
        _timerState.update {
            TimerState(seconds = null, initialSeconds = 0, isRunning = false)
        }
    }

    fun cancelNotification() {
        try {
            BakingTimerWorker.cancel(appContext)
        } catch (_: Exception) {
            // Ignore
        }
    }

    fun restoreFromTimestamp(endTimestamp: Long?, stepIndex: Int?, initialSeconds: Int?) {
        if (endTimestamp == null || stepIndex == null) {
            _timerState.update { TimerState() }
            return
        }
        val now = System.currentTimeMillis()
        if (now >= endTimestamp) {
            _timerState.update {
                TimerState(
                    seconds = null,
                    initialSeconds = initialSeconds ?: 0,
                    isRunning = false
                )
            }
            onTimerComplete?.invoke()
        } else {
            val remaining = ((endTimestamp - now) / 1000).toInt()
            _timerState.update {
                TimerState(
                    seconds = remaining,
                    initialSeconds = initialSeconds ?: remaining,
                    isRunning = true,
                    endTimestamp = endTimestamp,
                    stepIndex = stepIndex
                )
            }
            startTick()
        }
    }

    fun syncToStep(currentStepIndex: Int): Boolean {
        val state = _timerState.value
        return if (state.stepIndex != currentStepIndex) {
            reset()
            false
        } else {
            true
        }
    }
}
