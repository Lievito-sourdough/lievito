package com.lievito.app.feature_profile.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_followers.domain.usecase.FollowUseCase
import com.lievito.app.feature_followers.domain.usecase.IsFollowingUseCase
import com.lievito.app.feature_followers.domain.usecase.UnfollowUseCase
import com.lievito.app.feature_posts.domain.model.User
import com.lievito.app.feature_posts.domain.usecase.GetPostsByUserUseCase
import com.lievito.app.feature_profile.data.network.source.ProfileRemoteDataSource
import com.lievito.app.feature_profile.domain.usecase.GetProfileUseCase
import com.lievito.app.feature_profile.presentation.contract.ProfileEvent
import com.lievito.app.feature_profile.presentation.contract.ProfileIntent
import com.lievito.app.feature_profile.presentation.contract.ProfileTab
import com.lievito.app.feature_profile.presentation.contract.ProfileUiState
import com.lievito.app.feature_recipe.domain.model.RecipeFilters
import com.lievito.app.feature_recipe.domain.usecase.GetRecipesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getProfileUseCase: GetProfileUseCase,
    private val followUseCase: FollowUseCase,
    private val unfollowUseCase: UnfollowUseCase,
    private val isFollowingUseCase: IsFollowingUseCase,
    private val getPostsByUserUseCase: GetPostsByUserUseCase,
    private val getRecipesUseCase: GetRecipesUseCase,
    private val profileRemoteDataSource: ProfileRemoteDataSource
) : ViewModel() {

    private val userId: String? = savedStateHandle["userId"]

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _intent = Channel<ProfileIntent>(Channel.BUFFERED)
    val intent = _intent.receiveAsFlow()

    init {
        onEvent(ProfileEvent.LoadProfile(userId))
    }

    fun onEvent(event: ProfileEvent) {
        when (event) {
            is ProfileEvent.LoadProfile -> loadProfile(event.userId)
            is ProfileEvent.OnEditProfileClick -> {
                viewModelScope.launch {
                    _intent.send(ProfileIntent.NavigateToEditProfile)
                }
            }
            is ProfileEvent.OnFollowClick -> toggleFollow(true)
            is ProfileEvent.OnUnfollowClick -> toggleFollow(false)
            is ProfileEvent.OnTabSelected -> {
                _uiState.update { it.copy(activeTab = event.tab) }
            }
            is ProfileEvent.OnSettingsClick -> {
                viewModelScope.launch {
                    _intent.send(ProfileIntent.NavigateToSettings)
                }
            }
            is ProfileEvent.OnSearchClick -> {
                viewModelScope.launch {
                    _intent.send(ProfileIntent.NavigateToSearch)
                }
            }
            is ProfileEvent.OnBackClick -> {
                viewModelScope.launch {
                    _intent.send(ProfileIntent.NavigateBack)
                }
            }
            is ProfileEvent.OnRefresh -> loadProfile(userId)
            is ProfileEvent.OnLogoutClick -> {}
        }
    }

    private fun loadProfile(requestedUserId: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val currentUserId = profileRemoteDataSource.getCurrentUserId()
                val targetUserId = requestedUserId ?: currentUserId
                Log.d("profile vm", "current $currentUserId target $targetUserId")
                if (targetUserId == null) {
                    _uiState.update { it.copy(isLoading = false, error = "User not found") }
                    return@launch
                }

                val profile = getProfileUseCase(targetUserId)
                Log.d("profile vm", "$profile")
                val isMyProfile = targetUserId == currentUserId

                Log.d("profile vm", "is my profile $isMyProfile")
                val isFollowing = if (!isMyProfile) {
                    isFollowingUseCase(User(profile.id, profile.username, profile.displayName, profile.profilePicture))
                } else {
                    false
                }

                _uiState.update { 
                    it.copy(
                        profile = profile,
                        isLoading = false,
                        isMyProfile = isMyProfile,
                        isFollowing = isFollowing
                    )
                }

                // Fetch posts and recipes for the user
                fetchUserPosts(targetUserId)
                fetchUserRecipes(targetUserId)
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Failed to load profile") }
            }
        }
    }

    private fun fetchUserPosts(userId: String) {
        viewModelScope.launch {
            try {
                val posts = getPostsByUserUseCase(userId)
                _uiState.update { it.copy(posts = posts) }
            } catch (e: Exception) {
                // Log or handle error fetching posts
            }
        }
    }

    private fun fetchUserRecipes(userId: String) {
        viewModelScope.launch {
            getRecipesUseCase(RecipeFilters(authorId = userId)).collect { result ->
                if (result is Resource.Success) {
                    _uiState.update { it.copy(recipes = result.data.recipes) }
                }
            }
        }
    }

    private fun toggleFollow(follow: Boolean) {
        Log.d("profile vm", "follow: $follow, profile: ${_uiState.value.profile}")
        val profile = _uiState.value.profile ?: return
        viewModelScope.launch {
            try {
                val user = User(profile.id, profile.username, profile.displayName, profile.profilePicture)
                if (follow) {
                    followUseCase(user)
                } else {
                    unfollowUseCase(user)
                }
                _uiState.update { it.copy(isFollowing = follow) }
                // Optionally refresh profile to update follower count
                loadProfile(profile.id)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }
}
