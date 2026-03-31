package com.lievito.app.feature_onboarding.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp


// TODO: Find better name for file
@Composable
fun BackAndNextButtons(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(12.dp),
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    backContent: @Composable (RowScope.() -> Unit) = {},
    nextContent: @Composable (RowScope.() -> Unit) = {},
    nextWeight: Float,
    onNavigateBack: () -> Unit,
    onNavigateNext: () -> Unit,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalAlignment = verticalAlignment
    ) {
        OutlinedButton(
            onClick = onNavigateBack,
        ) {
            backContent()
        }
        Button(
            onClick = onNavigateNext,
            modifier = Modifier.weight(nextWeight),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            nextContent()
        }
    }
}


/**
 * Adaptive screen layout for onboarding screens
 */
@Composable
fun OnboardingScreenLayout(
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 32.dp,
    topExtraPadding: Dp = 12.dp,
    bottomBar: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = horizontalPadding)
            .padding(top = topExtraPadding)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content
        )

        bottomBar()
    }
}

/**
 * Bottom actions for onboarding screens, adaptive
 */
@Composable
fun OnboardingBottomActions(
    isLoading: Boolean,
    onNavigateBack: () -> Unit,
    onNavigateNext: () -> Unit,
    modifier: Modifier = Modifier,
    backContent: @Composable RowScope.() -> Unit,
    nextContent: @Composable RowScope.() -> Unit,
) {
    if (isLoading) {
        CircularProgressIndicator(
            modifier = modifier
                .padding(top = 16.dp, bottom = 24.dp)
        )
    } else {
        BackAndNextButtons(
            modifier = modifier
                .fillMaxWidth()
                .imePadding()
                .padding(top = 16.dp, bottom = 24.dp),
            backContent = backContent,
            nextContent = nextContent,
            nextWeight = 1f,
            onNavigateBack = onNavigateBack,
            onNavigateNext = onNavigateNext
        )
    }
}