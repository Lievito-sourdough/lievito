package com.lievito.app.feature_baking.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun BakingTimer(
    remainingSeconds: Int?,
    initialSeconds: Int,
    isRunning: Boolean,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val minutes = (remainingSeconds ?: 0) / 60
    val seconds = (remainingSeconds ?: 0) % 60
    val progress = if (initialSeconds > 0 && remainingSeconds != null) {
        remainingSeconds.toFloat() / initialSeconds
    } else 1f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = String.format("%02d:%02d", minutes, seconds),
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
            color = if (remainingSeconds != null && remainingSeconds <= 60) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            when {
                remainingSeconds == null -> {
                    Button(onClick = onStart) {
                        Text("Start Timer")
                    }
                }

                isRunning -> {
                    Button(onClick = onPause) {
                        Text("Pause")
                    }
                    OutlinedButton(onClick = onReset) {
                        Text("Reset")
                    }
                }

                else -> {
                    Button(onClick = onResume) {
                        Text("Resume")
                    }
                    OutlinedButton(onClick = onReset) {
                        Text("Reset")
                    }
                }
            }
        }
    }
}
