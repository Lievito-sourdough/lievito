package com.lievito.app.feature_recipe.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.lievito.app.feature_recipe.domain.model.UserRef

/**
 * State holder for recipe author chip.
 *
 * @property author The author reference
 * @property onClick Callback when author is clicked (for profile navigation)
 */
data class RecipeAuthorChipState(
    val author: UserRef,
    val onClick: (() -> Unit)? = null
)

/**
 * Creates a RecipeAuthorChipState.
 *
 * @param author The author reference
 * @param onClick Optional callback for author click
 */
@Composable
fun rememberRecipeAuthorChipState(
    author: UserRef,
    onClick: (() -> Unit)? = null
): RecipeAuthorChipState = RecipeAuthorChipState(
    author = author,
    onClick = onClick
)

/**
 * Composable for displaying author information chip.
 *
 * TODO: Implement design
 * - Small avatar/thumbnail
 * - Author name
 * - Optional "official" badge
 * - Clickable to navigate to author profile
 *
 * @param state The author chip state
 * @param modifier Optional modifier
 */
@Composable
fun RecipeAuthorChip(
    state: RecipeAuthorChipState,
    modifier: Modifier = Modifier
) {
    // TODO: Implement design
    // - Row with avatar and text
    // - Small circular avatar image
    // - Author name text
    // - Optional verified/official badge icon
}
