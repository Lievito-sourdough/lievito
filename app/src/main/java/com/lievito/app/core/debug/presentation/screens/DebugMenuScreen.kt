package com.lievito.app.core.debug.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Debug menu that shows on 5 times press on build menu.
 * Just extend this with whatever is useful for debugging or manual testing
 */
@Composable
fun DebugMenuScreen(
    onNavigateToImagePickerTest: () -> Unit,
    onNavigateToDebugPreference: () -> Unit,
    onNavigateToHome: () -> Unit,

    onNavigateToDebugBaking: () -> Unit,
    onNavigateToBakingList: () -> Unit,
    onNavigateToDebugFollowers: () -> Unit,

    onNavigateToCreateStarter: () -> Unit,
    onNavigateToStartersOverview: () -> Unit,
    onNavigateToStarterDetails:()-> Unit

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


        Button(onClick = onNavigateToDebugBaking) {
            Text("Debug Baking")
        }

        Button(onClick = onNavigateToBakingList) {
            Text("My Baking Sessions")

            Button(onClick = onNavigateToCreateStarter) {
                Text("Create starter")
            }

            Button(onClick = onNavigateToStartersOverview) {
                Text("Starters overview")
            }
            Button(onClick = onNavigateToStarterDetails) {
                Text("Starter details")
            }
        }

        Button(onClick = onNavigateToDebugFollowers) {
            Text("Debug Followers")
        }
    }
}
