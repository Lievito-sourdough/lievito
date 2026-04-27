package com.lievito.app.feature_baking.presentation.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.lievito.app.R.drawable.ic_arrow_back
import com.lievito.app.feature_baking.presentation.components.BakingNavigation
import com.lievito.app.feature_baking.presentation.components.BakingProgressIndicator
import com.lievito.app.feature_baking.presentation.components.BakingStepCard
import com.lievito.app.feature_baking.presentation.components.CompactTimerBar
import com.lievito.app.feature_baking.presentation.contract.BakingSessionEvent
import com.lievito.app.feature_baking.presentation.contract.BakingSessionIntent
import com.lievito.app.feature_baking.presentation.contract.BakingSessionUiState
import com.lievito.app.feature_baking.presentation.viewmodel.BakingSessionViewModel
import com.lievito.app.feature_recipe.domain.model.RecipeType
import com.lievito.app.feature_recipe.presentation.components.IngredientList

/**
 * Composable function for displaying a baking session screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BakingSessionScreen(
    modifier: Modifier = Modifier,
    viewModel: BakingSessionViewModel = hiltViewModel(),
    onBackClick: () -> Unit,
    onViewOverview: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateToCreateStarter: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var pendingTimerSeconds by remember { mutableStateOf<Int?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) pendingTimerSeconds?.let { viewModel.onEvent(BakingSessionEvent.OnStartTimer(it)) }
        pendingTimerSeconds = null
    }

    DisposableEffect(Unit) {
        viewModel.onAppResume()
        onDispose { }
    }

    LaunchedEffect(Unit) {
        viewModel.intent.collect { intent ->
            when (intent) {
                is BakingSessionIntent.ShowOverview -> onViewOverview()
                is BakingSessionIntent.NavigateBack -> onBackClick()
                is BakingSessionIntent.NavigateHome -> onNavigateHome()
                is BakingSessionIntent.NavigateToCreateStarter -> onNavigateToCreateStarter()
            }
        }
    }

    val onStartTimer: (Int) -> Unit = { seconds ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPermission = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                viewModel.onEvent(BakingSessionEvent.OnStartTimer(seconds))
            } else {
                pendingTimerSeconds = seconds
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            viewModel.onEvent(BakingSessionEvent.OnStartTimer(seconds))
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(uiState.recipe?.name ?: "Baking") },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Icon(painterResource(ic_arrow_back), "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        when {
            uiState.error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(uiState.error ?: "Unknown error")
                        TextButton(onClick = onBackClick) { Text("Go Back") }
                    }
                }
            }

            uiState.recipe != null && uiState.currentStep != null -> {
                BakingSessionContent(
                    uiState = uiState,
                    onTimerStart = onStartTimer,
                    onPrevious = { viewModel.onEvent(BakingSessionEvent.OnPreviousStep) },
                    onNext = { viewModel.onEvent(BakingSessionEvent.OnNextStep) },
                    onCompleteBaking = { viewModel.onEvent(BakingSessionEvent.OnCompleteBaking) },
                    onToggleStepComplete = { viewModel.onEvent(BakingSessionEvent.OnToggleStepComplete) },
                    onViewOverview = { viewModel.onEvent(BakingSessionEvent.OnViewOverview) },
                    onPauseTimer = { viewModel.onEvent(BakingSessionEvent.OnPauseTimer) },
                    onResumeTimer = { viewModel.onEvent(BakingSessionEvent.OnResumeTimer) },
                    onResetTimer = { viewModel.onEvent(BakingSessionEvent.OnResetTimer) },
                    modifier = Modifier.padding(paddingValues),
                    onCompleteStarter = {viewModel.onEvent(BakingSessionEvent.OnCompleteStarter)}
                )
            }
        }
    }
}

@Composable
private fun BakingSessionContent(
    uiState: BakingSessionUiState,
    onTimerStart: (Int) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onCompleteBaking: () -> Unit,
    onToggleStepComplete: () -> Unit,
    onViewOverview: () -> Unit,
    onPauseTimer: () -> Unit,
    onResumeTimer: () -> Unit,
    onResetTimer: () -> Unit,
    modifier: Modifier = Modifier,
    onCompleteStarter: () -> Unit,
) {
    val step = uiState.currentStep ?: return

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            BakingProgressIndicator(
                completedSteps = uiState.completedSteps.size,
                totalSteps = uiState.totalSteps
            )

            Spacer(modifier = Modifier.height(16.dp))

            BakingStepCard(
                step = step,
                stepIndex = uiState.currentStepIndex,
                totalSteps = uiState.totalSteps,
                isCompleted = uiState.isStepCompleted,
                isCurrent = true,
                onToggleComplete = onToggleStepComplete
            )

            step.durationMinutes?.let { duration ->
                Spacer(modifier = Modifier.height(16.dp))
                CompactTimerBar(
                    timerSeconds = uiState.timerSeconds,
                    totalSeconds = duration * 60,
                    isRunning = uiState.isTimerRunning,
                    onStart = { onTimerStart(duration * 60) },
                    onPause = onPauseTimer,
                    onResume = onResumeTimer,
                    onReset = onResetTimer
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            TextButton(
                onClick = onViewOverview,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("View Recipe Overview")
            }

            if (uiState.scaledIngredients.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                IngredientList(
                    ingredients = uiState.scaledIngredients,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        BakingNavigation(
            canGoPrevious = uiState.currentStepIndex > 0,
            canGoNext = uiState.isStepCompleted,
            isLastStep = uiState.isLastStep,
            isStepCompleted = uiState.isStepCompleted,
            isStarter = uiState.recipe?.recipeType == RecipeType.STARTER,
            onPrevious = onPrevious,
            //onNext = if (uiState.isLastStep) onCompleteBaking else onNext
            onNext = when {
                uiState.isLastStep && uiState.recipe?.recipeType == RecipeType.STARTER -> onCompleteStarter
                uiState.isLastStep -> onCompleteBaking
                else -> onNext
            }
            onNext = if (uiState.isLastStep) onCompleteBaking else onNext,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 0.dp)
        )
    }
}
