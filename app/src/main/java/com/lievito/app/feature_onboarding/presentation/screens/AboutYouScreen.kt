package com.lievito.app.feature_onboarding.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lievito.app.R
import com.lievito.app.core.util.Preview
import com.lievito.app.feature_onboarding.presentation.components.OnboardingBottomActions
import com.lievito.app.feature_onboarding.presentation.components.OnboardingScreenLayout
import com.lievito.app.feature_onboarding.presentation.viewmodels.AboutYouAction
import com.lievito.app.feature_onboarding.presentation.viewmodels.AboutYouUiState
import com.lievito.app.feature_onboarding.presentation.viewmodels.AboutYouViewModel




private class AboutYouUiStateProvider : PreviewParameterProvider<AboutYouUiState> {
    private val uiStates = listOf(
        AboutYouUiState()
    )
    override val values = uiStates.asSequence()
}

@PreviewLightDark
@Composable
private fun PreviewStates(
    @PreviewParameter(AboutYouUiStateProvider::class) uiState: AboutYouUiState
    ){
        Preview {
            AboutYouScreenContent(
                uiState = uiState,
                onAction = {},
                onNavigateToWelcomeScreen = {},
                onNavigateToPreferences = {}
            )
        }
    }


@Composable
fun AboutYouScreen(
    onNavigateToWelcomeScreen: () -> Unit,
    onNavigateToPreferences: () -> Unit,
    viewModel: AboutYouViewModel = hiltViewModel()
){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()


    AboutYouScreenContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        onNavigateToWelcomeScreen = onNavigateToWelcomeScreen,
        onNavigateToPreferences = onNavigateToPreferences,
    )
}


@Composable
private fun AboutYouScreenContent(
    uiState: AboutYouUiState,
    onAction: (AboutYouAction) -> Unit,
    onNavigateToWelcomeScreen: () -> Unit,
    onNavigateToPreferences: () -> Unit



){
    OnboardingScreenLayout(
        bottomBar = {
            OnboardingBottomActions(
                isLoading = uiState.isLoading,
                onNavigateBack = onNavigateToWelcomeScreen,
                onNavigateNext = onNavigateToPreferences,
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
    ){
    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("About YOU!",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 62.dp, bottom = 16.dp),
            textAlign = TextAlign.Left)

        Text("Tell us about your sourdoughs so YOUR sourdough experience is the best possible!",
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            textAlign = TextAlign.Left)

        Spacer(modifier = Modifier.height(16.dp))


        Image(
            painter = painterResource(id = R.drawable.starter),
            contentDescription = "Sourdough starter"
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text("Do you have a starter?",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Left)
        
        val options = listOf("No", "Yes")
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth()
        ){
            options.forEachIndexed { index, label ->
                SegmentedButton(
                    selected = if (index == 0) !uiState.hasStarter else uiState.hasStarter,
                    onClick = {onAction(AboutYouAction.SetHasStarter(index==1))},
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = options.size
                    )
                ) {Text(label)}
            }
        }

        Spacer(modifier = Modifier.height(15.dp))

        Text("Experience",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Left)

        val optionsE = listOf("Beginner", "Intermediate", "Expert")
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth()
        ){
            optionsE.forEachIndexed { index, label ->
                SegmentedButton(
                    selected = uiState.experience == label,
                    onClick = {onAction(AboutYouAction.SetExperience(label))},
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




