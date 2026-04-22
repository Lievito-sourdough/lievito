package com.lievito.app.core.debug.presentation.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.feature_followers.domain.usecase.FollowUseCase
import com.lievito.app.feature_followers.domain.usecase.GetFollowingUseCase
import com.lievito.app.feature_followers.domain.usecase.IsFollowingUseCase
import com.lievito.app.feature_followers.domain.usecase.UnfollowUseCase
import com.lievito.app.feature_posts.domain.model.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DebugFollowersViewModel @Inject constructor(
    private val followUseCase: FollowUseCase,
    private val unfollowUseCase: UnfollowUseCase,
    private val isFollowingUseCase: IsFollowingUseCase,
    private val getFollowingUseCase: GetFollowingUseCase
) : ViewModel() {

    var uiState by mutableStateOf(DebugFollowersUiState())
        private set

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true)
            try {
                val following = getFollowingUseCase()
                uiState = uiState.copy(followingList = following, isLoading = false)
            } catch (e: Exception) {
                uiState = uiState.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun onUserIdChanged(userId: String) {
        uiState = uiState.copy(targetUserId = userId)
    }

    fun checkStatus() {
        val userId = uiState.targetUserId
        if (userId.isEmpty()) return

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true)
            try {
                val user = User(userId, "Dummy", "Dummy", "")
                val isFollowing = isFollowingUseCase(user)
                uiState = uiState.copy(isFollowingTarget = isFollowing, isLoading = false)
            } catch (e: Exception) {
                uiState = uiState.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun toggleFollow() {
        val userId = uiState.targetUserId
        if (userId.isEmpty()) return

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true)
            try {
                val user = User(userId, "Dummy", "Dummy", "")
                if (uiState.isFollowingTarget) {
                    unfollowUseCase(user)
                } else {
                    followUseCase(user)
                }
                checkStatus()
                refresh()
            } catch (e: Exception) {
                uiState = uiState.copy(isLoading = false, error = e.message)
            }
        }
    }
}

data class DebugFollowersUiState(
    val targetUserId: String = "",
    val isFollowingTarget: Boolean = false,
    val followingList: List<User> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
