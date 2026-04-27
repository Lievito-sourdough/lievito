package com.lievito.app.core.presentation.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.lievito.app.core.domain.model.TemperatureResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

/**
 * State holder for temperature sensing functionality.
 */
class TemperatureLauncherState(
    private val onLaunch: () -> Unit,
    val resultFlow: Flow<TemperatureResult>
) {
    fun launch() = onLaunch()
}

/**
 * Composable that provides temperature sensing functionality by managing the TemperatureDialog.
 * 
 * ## Usage
 * ```kotlin
 * val temperatureLauncher = rememberTemperatureLauncher()
 * 
 * LaunchedEffect(Unit) {
 *     temperatureLauncher.resultFlow.collect { result ->
 *         // Handle TemperatureResult
 *     }
 * }
 * 
 * Button(onClick = { temperatureLauncher.launch() }) {
 *     Text("Get Temperature")
 * }
 * ```
 */
@Composable
fun rememberTemperatureLauncher(): TemperatureLauncherState {
    val scope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }
    val resultFlow = remember { MutableSharedFlow<TemperatureResult>(replay = 1) }

    if (showDialog) {
        TemperatureDialog(
            onDismissRequest = { result ->
                showDialog = false
                scope.launch {
                    resultFlow.emit(result)
                }
            }
        )
    }

    return remember {
        TemperatureLauncherState(
            onLaunch = { showDialog = true },
            resultFlow = resultFlow.asSharedFlow()
        )
    }
}
