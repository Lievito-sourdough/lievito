package com.lievito.app.feature_baking.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Composable function for displaying a baking step.
 */
@Composable
fun BakingNavigation(
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    isLastStep: Boolean,
    isStepCompleted: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    isStarter: Boolean = false,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            onClick = onPrevious,
            enabled = canGoPrevious,
            modifier = Modifier.weight(1f)
        ) {
            Text("Previous")
        }

        if (isLastStep) {
            Button(
                onClick = onNext,
                enabled = isStepCompleted,
                modifier = Modifier.weight(1f)
            ) {
                Text(if(isStarter) "Save Starter" else "Complete Baking")
            }
        } else {
            Button(
                onClick = onNext,
                enabled = canGoNext,
                modifier = Modifier.weight(1f)
            ) {
                Text("Next Step")
            }
        }
    }
}
