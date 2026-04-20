package com.lievito.app.feature_baking.presentation.components

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Composable function for displaying a compact timer bar.
 */
@SuppressLint("DefaultLocale")
@Composable
fun CompactTimerBar(
    modifier: Modifier = Modifier,
    timerSeconds: Int?,
    totalSeconds: Int,
    isRunning: Boolean,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onReset: () -> Unit,
) {
    val displaySeconds = timerSeconds ?: totalSeconds
    val minutes = displaySeconds / 60
    val seconds = displaySeconds % 60

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = String.format("%02d:%02d", minutes, seconds),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = when {
                    timerSeconds == null -> MaterialTheme.colorScheme.onSurfaceVariant
                    timerSeconds <= 60 -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.primary
                }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                when {
                    timerSeconds == null -> {
                        Button(onClick = onStart) { Text("Start") }
                    }

                    isRunning -> {
                        OutlinedButton(onClick = onPause) { Text("Pause") }
                        OutlinedButton(onClick = onReset) { Text("Reset") }
                    }

                    else -> {
                        Button(onClick = onResume) { Text("Resume") }
                        OutlinedButton(onClick = onReset) { Text("Reset") }
                    }
                }
            }
        }
    }
}
