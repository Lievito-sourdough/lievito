package com.lievito.app.feature_recipe.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lievito.app.feature_recipe.domain.model.RecipeType
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormEvent
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormUiState

@Composable
fun TypeSelectionStep(
    modifier: Modifier = Modifier,
    uiState: RecipeFormUiState,
    onEvent: (RecipeFormEvent) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "What are you making?",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Select the type of recipe",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            RecipeTypeCard(
                title = "Starter",
                description = "Create a new sourdough starter",
                emoji = "🌾",
                isSelected = uiState.recipeType == RecipeType.STARTER,
                onClick = { onEvent(RecipeFormEvent.OnRecipeTypeChange(RecipeType.STARTER)) },
                modifier = Modifier.weight(1f)
            )
            RecipeTypeCard(
                title = "Sourdough",
                description = "Artisan sourdough bread",
                emoji = "🍞",
                isSelected = uiState.recipeType == RecipeType.SOURDOUGH,
                onClick = { onEvent(RecipeFormEvent.OnRecipeTypeChange(RecipeType.SOURDOUGH)) },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        RecipeTypeCard(
            title = "Bread",
            description = "Regular bread with yeast",
            emoji = "🥖",
            isSelected = uiState.recipeType == RecipeType.BREAD,
            onClick = { onEvent(RecipeFormEvent.OnRecipeTypeChange(RecipeType.BREAD)) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun RecipeTypeCard(
    modifier: Modifier = Modifier,
    title: String,
    description: String,
    emoji: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(160.dp)
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = emoji, style = MaterialTheme.typography.headlineLarge)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
