package com.lievito.app.feature_onboarding.presentation.screens

import android.R.attr.button
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lievito.app.R
import com.lievito.app.feature_onboarding.presentation.components.OnboardingBottomActions
import com.lievito.app.feature_onboarding.presentation.components.OnboardingScreenLayout
import com.lievito.app.feature_onboarding.presentation.viewmodels.AboutYouUiState
import com.lievito.app.feature_onboarding.presentation.viewmodels.PreferencesUiState
import com.lievito.app.core.util.Preview
import com.lievito.app.feature_onboarding.presentation.viewmodels.AboutYouAction
import com.lievito.app.feature_onboarding.presentation.viewmodels.AboutYouViewModel
import com.lievito.app.feature_onboarding.presentation.viewmodels.PreferencesAction
import com.lievito.app.feature_onboarding.presentation.viewmodels.PreferencesViewModel

private class PreferencesUiStateProvider : PreviewParameterProvider<PreferencesUiState> {
    private val uiStates = listOf(
        PreferencesUiState()
    )
    override val values = uiStates.asSequence()
}


@PreviewLightDark
@Composable
private fun PreviewStates(
    @PreviewParameter (PreferencesUiStateProvider::class) uiState: PreferencesUiState
){
    Preview{
        PreferencesScreenContent(
            uiState = uiState,
            onAction = {},
            onNavigateToAboutYouScreen = {},
            onNavigateToRegister = {}
        )
    }
}

@Composable
fun PreferencesScreen(
    onNavigateToAboutYouScreen: () -> Unit,
    onNavigateToRegister: () -> Unit,
    viewModel: PreferencesViewModel = hiltViewModel()
){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()


    PreferencesScreenContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        onNavigateToAboutYouScreen = onNavigateToAboutYouScreen,
        onNavigateToRegister = onNavigateToRegister
    )
}

@Composable
private fun PreferencesScreenContent(
    uiState: PreferencesUiState,
    onAction: (PreferencesAction) -> Unit,
    onNavigateToAboutYouScreen: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    OnboardingScreenLayout(
        bottomBar = {
            OnboardingBottomActions(
                isLoading = uiState.isLoading,
                onNavigateBack = onNavigateToAboutYouScreen,
                onNavigateNext = onNavigateToRegister,
                backContent = { Text("Go back") },
                nextContent = {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_forward),
                        contentDescription = "Continue",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.padding(2.dp))
                    Text("Continue", maxLines = 1)
                }
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "Preferences",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 62.dp, bottom = 16.dp),
                textAlign = TextAlign.Left
            )

            Text("Change visibility and notifications to your liking. Can be changed later",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                textAlign = TextAlign.Left)

            Spacer(modifier = Modifier.height(16.dp))

            Image(
                painter = painterResource(id = R.drawable.starter),
                contentDescription = "Sourdough bread"
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text("Profile visability",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Left)

            val options = listOf("Private", "Friends", "Public")
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth()
            ){
                options.forEachIndexed { index, label ->
                    SegmentedButton(
                        selected = uiState.visibility == label,
                        onClick = {onAction(PreferencesAction.SetVisibility(label))},
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = options.size
                        )
                    ) {Text(label)}
                }
            }

            Spacer(modifier = Modifier.height(15.dp))

            Text("Notifications?",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Left)

            val optionsE = listOf("None", "Followers", "Everything")
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth()
            ){
                optionsE.forEachIndexed { index, label ->
                    SegmentedButton(
                        selected = uiState.notifications == label,
                        onClick = {onAction(PreferencesAction.SetNotifications(label))},
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = optionsE.size
                        )
                    ) {Text(label)}
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}