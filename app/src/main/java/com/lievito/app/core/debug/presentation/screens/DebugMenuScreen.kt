package com.lievito.app.core.debug.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lievito.app.core.domain.model.TemperatureResult
import com.lievito.app.core.presentation.component.rememberTemperatureLauncher
import androidx.compose.runtime.LaunchedEffect

/**
 * Debug menu that shows on 5 times press on build menu.
 * Just extend this with whatever is useful for debugging or manual testing
 */
@Composable
fun DebugMenuScreen(
    onNavigateToImagePickerTest: () -> Unit,
    onNavigateToDebugPreference: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToBakingList: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Debug Menu",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Select a test screen:",
            style = MaterialTheme.typography.bodyLarge
        )

        Button(onClick = onNavigateToImagePickerTest) {
            Text("Image Picker Test")
        }

        Button(onClick = onNavigateToDebugPreference) {
            Text("Debug Preference Test")
        }

        Button(onClick = onNavigateToHome) {
            Text("Back to Home")
        }

        val temperatureLauncher = rememberTemperatureLauncher()
        var lastTemperatureResult by remember { mutableStateOf<TemperatureResult?>(null) }

        LaunchedEffect(Unit) {
            temperatureLauncher.resultFlow.collect { result ->
                lastTemperatureResult = result
            }
        }

        Button(onClick = { temperatureLauncher.launch() }) {
            Text("Temperature Dialog Test")
        }

        lastTemperatureResult?.let { result ->
            val resultText = when (result) {
                is TemperatureResult.Success -> "Success: ${result.temperature}°C"
                is TemperatureResult.Battery -> "Battery (Unreliable): ${result.temperature}°C"
                TemperatureResult.Cancelled -> "Cancelled"
                is TemperatureResult.Error -> "Error: ${result.message}"
                TemperatureResult.SensorNotAvailable -> "Sensor Not Available"
            }
            Text(
                text = "Last Result: $resultText",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        Button(onClick = onNavigateToBakingList) {
            Text("My Baking Sessions")
        }
    }
}
