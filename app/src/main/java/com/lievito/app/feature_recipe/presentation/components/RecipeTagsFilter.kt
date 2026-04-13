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
import com.lievito.app.feature_recipe.domain.model.Tag

data class RecipeTagsFilterState(
    val availableTags: List<Tag> = emptyList(),
    val selectedTags: Set<String> = emptySet(),
    val onTagToggle: (String) -> Unit
)

@Composable
fun rememberRecipeTagsFilterState(
    availableTags: List<Tag> = emptyList(),
    selectedTags: Set<String> = emptySet(),
    onTagToggle: (String) -> Unit
): RecipeTagsFilterState = RecipeTagsFilterState(
    availableTags = availableTags,
    selectedTags = selectedTags,
    onTagToggle = onTagToggle
)

@Composable
fun RecipeTagsFilter(
    state: RecipeTagsFilterState,
    modifier: Modifier = Modifier
) {
    if (state.availableTags.isEmpty()) return

    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        state.availableTags.forEach { tag ->
            val isSelected = state.selectedTags.contains(tag.id)
            FilterChip(
                selected = isSelected,
                onClick = { state.onTagToggle(tag.id) },
                label = { Text(tag.name) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    }
}
