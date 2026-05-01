package com.lievito.app.feature_profile.presentation.contract

import com.lievito.app.feature_profile.domain.model.Profile

data class SearchProfilesUiState(
    val query: String = "",
    val results: List<Profile> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val canLoadMore: Boolean = true,
    val error: String? = null
)

sealed class SearchProfilesEvent {
    data class OnQueryChange(val query: String) : SearchProfilesEvent()
    data object OnLoadMore : SearchProfilesEvent()
    data class OnUserClick(val userId: String) : SearchProfilesEvent()
    object OnBackClick : SearchProfilesEvent()
}

sealed class SearchProfilesIntent {
    object NavigateBack : SearchProfilesIntent()
    data class NavigateToProfile(val userId: String) : SearchProfilesIntent()
}
