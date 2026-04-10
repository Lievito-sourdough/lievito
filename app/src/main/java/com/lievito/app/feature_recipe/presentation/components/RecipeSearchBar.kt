package com.lievito.app.feature_recipe.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * State holder for recipe search bar.
 *
 * @property query Current search query
 * @property isActive Whether search is focused
 * @property onQueryChange Callback when query changes
 * @property onSearch Callback when search is submitted
 * @property onClear Callback to clear search
 */
data class RecipeSearchBarState(
    val query: String = "",
    val isActive: Boolean = false,
    val onQueryChange: (String) -> Unit,
    val onSearch: (String) -> Unit,
    val onClear: () -> Unit
)

/**
 * Creates a RecipeSearchBarState.
 *
 * @param initialQuery Initial search query
 * @param onQueryChange Callback when query changes
 * @param onSearch Callback when search is submitted
 */
@Composable
fun rememberRecipeSearchBarState(
    initialQuery: String = "",
    onQueryChange: (String) -> Unit = {},
    onSearch: (String) -> Unit = {}
): RecipeSearchBarState {
    return RecipeSearchBarState(
        query = initialQuery,
        isActive = false,
        onQueryChange = onQueryChange,
        onSearch = onSearch,
        onClear = { onQueryChange("") }
    )
}

/**
 * Composable for recipe search input.
 *
 * TODO: Implement design
 * - TextField with search icon
 * - Clear button when query is not empty
 * - Optional voice search button
 * - Debounced search on query change
 *
 * @param state The search bar state
 * @param modifier Optional modifier
 */
@Composable
fun RecipeSearchBar(
    state: RecipeSearchBarState,
    modifier: Modifier = Modifier
) {
    // TODO: Implement design
    // - SearchBar or TextField with search icon
    // - trailingIcon for clear button
    // - keyboardActions for submit
}
