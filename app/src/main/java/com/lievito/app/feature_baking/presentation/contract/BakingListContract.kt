package com.lievito.app.feature_baking.presentation.contract

import com.lievito.app.feature_baking.domain.model.Baking

data class BakingListUiState(
    val bakings: List<Baking> = emptyList(),
    val recipeNames: Map<String, String> = emptyMap(),
    val filter: BakingFilter = BakingFilter.ALL,
    val recipeIdFilter: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

enum class BakingFilter {
    ALL, IN_PROGRESS, COMPLETED
}

sealed class BakingListEvent {
    data object Refresh : BakingListEvent()
    data class OnFilterChanged(val filter: BakingFilter) : BakingListEvent()
    data class OnDeleteBaking(val id: String) : BakingListEvent()
}

sealed class BakingListIntent {
    data class NavigateToSession(val bakingId: String) : BakingListIntent()
    data class StartNewBaking(val recipeId: String) : BakingListIntent()
}
