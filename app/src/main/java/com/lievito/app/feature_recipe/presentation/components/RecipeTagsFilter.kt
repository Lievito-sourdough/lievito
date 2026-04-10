package com.lievito.app.feature_recipe.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.lievito.app.feature_recipe.domain.model.Tag

/**
 * State holder for tags filter component.
 *
 * @property availableTags All available tags
 * @property selectedTags Currently selected tags
 * @property onTagToggle Callback when a tag is toggled
 */
data class RecipeTagsFilterState(
    val availableTags: List<Tag> = emptyList(),
    val selectedTags: Set<String> = emptySet(),
    val onTagToggle: (String) -> Unit
)

/**
 * Creates a RecipeTagsFilterState.
 *
 * @param availableTags All available tags
 * @param selectedTags Currently selected tags
 * @param onTagToggle Callback when a tag is toggled
 */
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

/**
 * Composable for displaying tag filter chips.
 *
 * TODO: Implement design
 * - Horizontal scrollable row of chips
 * - Selected vs unselected states
 * - Optional "Clear all" button
 *
 * @param state The tags filter state
 * @param modifier Optional modifier
 */
@Composable
fun RecipeTagsFilter(
    state: RecipeTagsFilterState,
    modifier: Modifier = Modifier
) {
    // TODO: Implement design
    // - Row with horizontal scroll (LazyRow)
    // - FilterChip components
    // - Selected state styling
}
