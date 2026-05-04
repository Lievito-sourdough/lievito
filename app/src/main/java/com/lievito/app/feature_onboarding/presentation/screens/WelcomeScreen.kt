package com.lievito.app.feature_onboarding.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.lievito.app.R

@Composable
fun WelcomeScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToAbout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp)
            .imePadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Welcome to Lievito",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Left
        )
        Text(
            "Begin your sourdough journey here!",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Left
        )

        Image(
            painter = painterResource(id = R.drawable.ic_launcher_foreground),
            contentDescription = "Lievito welcome",
            modifier = Modifier
                .fillMaxWidth()
                .height(500.dp)
                .padding(top = 50.dp, bottom = 25.dp),
            contentScale = ContentScale.Fit
        )
        Column {
            OutlinedButton(
                onClick = onNavigateToLogin,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_account_circle),
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Login")
            }

            Spacer(modifier = Modifier.height(15.dp))

            Button(
                onClick = onNavigateToAbout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(76.dp),
                shape = RoundedCornerShape(16.dp),

                ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_fast_forward),
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text("Get started", style = MaterialTheme.typography.headlineSmall)
            }
        }
    }
}


@Composable
@PreviewLightDark
fun WelcomeScreenPreview() {
    MaterialTheme {
            WelcomeScreen(onNavigateToLogin = {}, onNavigateToAbout = {})
    }
}
