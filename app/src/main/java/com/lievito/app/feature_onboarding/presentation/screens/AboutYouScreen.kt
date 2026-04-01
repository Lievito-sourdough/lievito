package com.lievito.app.feature_onboarding.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.lievito.app.R
import com.lievito.app.core.presentation.theme.LievitoTheme

@Composable
fun AboutYouScreen(
    onNavigateToWelcomeScreen: () -> Unit,
    onNavigateToPreferences: () -> Unit
){
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("About YOU!",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Left)

        Text("Tell us about your sourdoughs so YOUR sourdough experience is the best possible!",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Left)

        Image(
            painter = painterResource(id = R.drawable.starter),
            contentDescription = "Sourdough starter"
        )
    }
}


@PreviewLightDark
@Composable
fun AboutYouScreenPreview() {
    MaterialTheme {
        AboutYouScreen(
            onNavigateToWelcomeScreen = {},
            onNavigateToPreferences = {}
        )
    }
}