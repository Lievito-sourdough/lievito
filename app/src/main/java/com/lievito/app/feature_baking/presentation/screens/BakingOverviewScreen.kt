package com.lievito.app.feature_baking.presentation.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.lievito.app.R.drawable.ic_arrow_back
import com.lievito.app.feature_recipe.presentation.components.IngredientList
import com.lievito.app.feature_recipe.presentation.components.RecipeDetailHeader
import com.lievito.app.feature_recipe.presentation.components.RecipeStepList
import com.lievito.app.feature_baking.presentation.contract.BakingOverviewEvent
import com.lievito.app.feature_baking.presentation.viewmodel.BakingOverviewViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BakingOverviewScreen(
    modifier: Modifier = Modifier,
    viewModel: BakingOverviewViewModel = hiltViewModel(),
    onBackClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Recipe Overview") },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Icon(
                            painter = painterResource(ic_arrow_back),
                            contentDescription = "Back"
                        )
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
                        Text(text = uiState.error ?: "Unknown error")
                        TextButton(onClick = onBackClick) {
                            Text("Go Back")
                        }
                    }
                }
            }

            else -> {
                uiState.recipe?.let { recipe ->
                    RecipeDetailHeader(
                        recipe = recipe,
                        currentImageIndex = uiState.currentImageIndex,
                        onImagePageChanged = { viewModel.onEvent(BakingOverviewEvent.OnImagePageChanged(it)) },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    )
                }
            }
        }
    }
}
