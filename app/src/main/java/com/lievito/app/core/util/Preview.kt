package com.lievito.app.core.util

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.lievito.app.core.presentation.theme.LievitoTheme

/**
 * Helper function to write previews with proper theming quicker. Not sure if if should wrap in a
 * box or not. Perhaps we should have different version based on if we want a background or not
 * @param content Whatever composable function you want to preview
 */
@Composable
fun Preview(
    content: @Composable () -> Unit
) {
    LievitoTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                content()
            }

        }
    }

}
