package com.lievito.app.feature_baking.presentation.contract

import com.lievito.app.feature_baking.domain.model.Baking

/**
 * Data class representing the state of the baking list screen.
 */
data class BakingListUiState(
    val bakings: List<Baking> = emptyList(),
    val recipeNames: Map<String, String> = emptyMap(),
    val filter: BakingFilter = BakingFilter.ALL,
    val recipeIdFilter: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * Enum representing the different filters available for the baking list.
 */
enum class BakingFilter {
    ALL, IN_PROGRESS, COMPLETED
}

/**
 * Sealed class representing the different events that can occur in the baking list screen.
 */
sealed class BakingListEvent {
    data object Refresh : BakingListEvent()
    data class OnFilterChanged(val filter: BakingFilter) : BakingListEvent()
    data class OnDeleteBaking(val id: String) : BakingListEvent()
}

/**
 * Sealed class representing the different intents that can occur in the baking list screen.
 */
sealed class BakingListIntent {
    data class NavigateToSession(val bakingId: String) : BakingListIntent()
    data class StartNewBaking(val recipeId: String) : BakingListIntent()
}
