package com.lievito.app.feature_recipe.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.lievito.app.feature_recipe.domain.model.Tag

/**
 * State holder for tag selector component.
 *
 * @property availableTags All available tags
 * @property selectedTags Currently selected tags
 * @property onTagToggle Callback when a tag is toggled
 * @property onCreateTag Callback to create a new tag
 */
data class TagSelectorState(
    val availableTags: List<Tag> = emptyList(),
    val selectedTags: Set<String> = emptySet(),
    val onTagToggle: (String) -> Unit,
    val onCreateTag: ((String) -> Unit)? = null
)

/**
 * Creates a TagSelectorState.
 *
 * @param availableTags All available tags
 * @param selectedTags Currently selected tags
 * @param onTagToggle Callback when a tag is toggled
 * @param onCreateTag Optional callback to create a new tag
 */
@Composable
fun rememberTagSelectorState(
    availableTags: List<Tag> = emptyList(),
    selectedTags: Set<String> = emptySet(),
    onTagToggle: (String) -> Unit,
    onCreateTag: ((String) -> Unit)? = null
): TagSelectorState = TagSelectorState(
    availableTags = availableTags,
    selectedTags = selectedTags,
    onTagToggle = onTagToggle,
    onCreateTag = onCreateTag
)

/**
 * Composable for selecting tags from available options.
 *
 * TODO: Implement design
 * - FlowRow or LazyRow of tag chips
 * - Selected vs unselected states
 * - "Create new tag" option if onCreateTag provided
 * - Search/filter if many tags
 *
 * @param state The tag selector state
 * @param modifier Optional modifier
 */
@Composable
fun TagSelector(
    state: TagSelectorState,
    modifier: Modifier = Modifier
) {
    // TODO: Implement design
    // - FlowRow with FilterChip components
    // - Selected state styling
    // - "Create tag" button/dialog if onCreateTag != null
}

/**
 * Composable for creating a new tag.
 *
 * TODO: Implement design
 * - TextField for tag name
 * - Save/Cancel buttons
 * - Validation feedback
 *
 * @param onSave Callback with new tag name
 * @param onCancel Callback to cancel
 * @param modifier Optional modifier
 */
@Composable
fun CreateTagDialog(
    onSave: (String) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    // TODO: Implement design
    // - AlertDialog
    // - TextField for tag name
    // - Save/Cancel buttons
}
