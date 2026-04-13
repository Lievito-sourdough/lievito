package com.lievito.app.feature_recipe.presentation.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lievito.app.feature_recipe.domain.model.RecipeType

data class RecipeTypeFilterState(
    val selectedType: RecipeType?,
    val onTypeToggle: (RecipeType?) -> Unit
)

@Composable
fun rememberRecipeTypeFilterState(
    selectedType: RecipeType?,
    onTypeToggle: (RecipeType?) -> Unit
): RecipeTypeFilterState = RecipeTypeFilterState(
    selectedType = selectedType,
    onTypeToggle = onTypeToggle
)

@Composable
fun RecipeTypeFilter(
    state: RecipeTypeFilterState,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val options = listOf(
            null to "All",
            RecipeType.STARTER to "Starters",
            RecipeType.SOURDOUGH to "Sourdough",
            RecipeType.BREAD to "Bread"
        )

        options.forEach { (type, label) ->
            val isSelected = state.selectedType == type
            FilterChip(
                selected = isSelected,
                onClick = { state.onTypeToggle(type) },
                label = { Text(label) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    }
}
