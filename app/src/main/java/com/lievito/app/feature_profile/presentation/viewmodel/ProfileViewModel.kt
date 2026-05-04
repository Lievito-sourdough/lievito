package com.lievito.app.feature_profile.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_followers.domain.usecase.FollowUseCase
import com.lievito.app.feature_followers.domain.usecase.IsFollowingUseCase
import com.lievito.app.feature_followers.domain.usecase.UnfollowUseCase
import com.lievito.app.feature_posts.domain.model.Comment
import com.lievito.app.feature_posts.domain.model.User
import com.lievito.app.feature_posts.presentation.viewmodel.CommentWithReplies
import com.lievito.app.feature_posts.domain.usecase.DeleteCommentUseCase
import com.lievito.app.feature_posts.domain.usecase.GetDetailedPostUseCase
import com.lievito.app.feature_posts.domain.usecase.GetPostsByUserUseCase
import com.lievito.app.feature_posts.domain.usecase.GetRepliesUseCase
import com.lievito.app.feature_posts.domain.usecase.LikeCommentUseCase
import com.lievito.app.feature_posts.domain.usecase.LikePostUseCase
import com.lievito.app.feature_posts.domain.usecase.UnlikeCommentUseCase
import com.lievito.app.feature_posts.domain.usecase.UnlikePostUseCase
import com.lievito.app.feature_posts.domain.usecase.UpsertCommentUseCase
import com.lievito.app.feature_posts.domain.usecase.UpsertReplyUseCase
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
    private val likePostUseCase: LikePostUseCase,
    private val unlikePostUseCase: UnlikePostUseCase,
    private val getDetailedPostUseCase: GetDetailedPostUseCase,
    private val getRepliesUseCase: GetRepliesUseCase,
    private val upsertCommentUseCase: UpsertCommentUseCase,
    private val upsertReplyUseCase: UpsertReplyUseCase,
    private val deleteCommentUseCase: DeleteCommentUseCase,
    private val likeCommentUseCase: LikeCommentUseCase,
    private val unlikeCommentUseCase: UnlikeCommentUseCase,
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
            is ProfileEvent.OnLikePost -> toggleLikePost(event.postId)
            is ProfileEvent.OnCommentClick -> selectPost(event.postId)
            is ProfileEvent.OnDismissComments -> dismissComments()
            is ProfileEvent.OnLikeComment -> likeComment(event.commentId)
            is ProfileEvent.OnToggleReplies -> toggleReplies(event.commentId)
            is ProfileEvent.OnReplyClick -> setReplyingTo(event.comment)
            is ProfileEvent.OnEditComment -> setEditingComment(event.comment)
            is ProfileEvent.OnDeleteComment -> deleteComment(event.commentId)
            is ProfileEvent.OnSendComment -> submitCommentOrReply(event.content)
            is ProfileEvent.OnRecipeClick -> {
                viewModelScope.launch {
                    _intent.send(ProfileIntent.NavigateToRecipeDetail(event.recipeId))
                }
            }
        }
    }

    private fun selectPost(postId: String) {
        val post = _uiState.value.posts.find { it.id == postId } ?: return
        _uiState.update { it.copy(selectedPost = post, comments = emptyList()) }
        fetchComments(postId)
    }

    private fun dismissComments() {
        _uiState.update { it.copy(selectedPost = null, comments = emptyList(), replyingTo = null, editingComment = null) }
    }

    private fun fetchComments(postId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCommentsLoading = true) }
            try {
                val detailedPost = getDetailedPostUseCase(postId)
                val commentsWithReplies = detailedPost.comments.map { comment ->
                    CommentWithReplies(
                        comment = comment,
                        replies = emptyList(),
                        isExpanded = false,
                        isLoadingReplies = false
                    )
                }.sortedBy { it.comment.createdAt }
                _uiState.update { it.copy(comments = commentsWithReplies, isCommentsLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isCommentsLoading = false, error = e.localizedMessage) }
            }
        }
    }

    private fun toggleReplies(commentId: String) {
        val currentComments = _uiState.value.comments
        val commentIndex = currentComments.indexOfFirst { it.comment.id == commentId }
        if (commentIndex == -1) return

        val commentWithReplies = currentComments[commentIndex]
        val isExpanding = !commentWithReplies.isExpanded

        if (isExpanding && commentWithReplies.comment.repliesCount > 0) {
            fetchReplies(commentId)
        } else {
            val updatedComments = currentComments.toMutableList().apply {
                this[commentIndex] = commentWithReplies.copy(isExpanded = isExpanding)
            }
            _uiState.update { it.copy(comments = updatedComments) }
        }
    }

    private fun fetchReplies(commentId: String) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(comments = state.comments.map {
                    if (it.comment.id == commentId) it.copy(isLoadingReplies = true) else it
                })
            }
            try {
                val replies = getRepliesUseCase(commentId).sortedBy { it.createdAt }
                _uiState.update { state ->
                    state.copy(comments = state.comments.map {
                        if (it.comment.id == commentId) it.copy(
                            replies = replies,
                            isExpanded = true,
                            isLoadingReplies = false
                        ) else it
                    })
                }
            } catch (e: Exception) {
                _uiState.update { state ->
                    state.copy(
                        comments = state.comments.map {
                            if (it.comment.id == commentId) it.copy(isLoadingReplies = false) else it
                        },
                        error = e.localizedMessage
                    )
                }
            }
        }
    }

    private fun likeComment(commentId: String) {
        val state = _uiState.value
        val comment = state.comments.map { it.comment }.find { it.id == commentId }
            ?: state.comments.flatMap { it.replies }.find { it.id == commentId }
            ?: return

        viewModelScope.launch {
            try {
                if (comment.isLikedByMe) {
                    unlikeCommentUseCase(commentId)
                } else {
                    likeCommentUseCase(commentId)
                }
                state.selectedPost?.id?.let { fetchComments(it) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.localizedMessage) }
            }
        }
    }

    private fun setReplyingTo(comment: Comment?) {
        _uiState.update { it.copy(replyingTo = comment, editingComment = null) }
    }

    private fun setEditingComment(comment: Comment?) {
        _uiState.update { it.copy(editingComment = comment, replyingTo = null) }
    }

    private fun deleteComment(commentId: String) {
        val state = _uiState.value
        val postId = state.selectedPost?.id ?: return

        viewModelScope.launch {
            try {
                deleteCommentUseCase(commentId)
                fetchComments(postId)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.localizedMessage) }
            }
        }
    }

    private fun submitCommentOrReply(content: String) {
        val state = _uiState.value
        val postId = state.selectedPost?.id ?: return

        viewModelScope.launch {
            try {
                val editingComment = state.editingComment
                val replyingTo = state.replyingTo

                val commentToUpsert = if (editingComment != null) {
                    editingComment.copy(content = content)
                } else {
                    Comment(
                        id = "",
                        content = content,
                        createdAt = "",
                        updatedAt = "",
                        author = User(
                            userId = state.currentUserId ?: "",
                            username = "",
                            displayName = "",
                            profilePicture = ""
                        ),
                        repliesCount = 0,
                        likes = 0,
                        parentId = replyingTo?.id,
                        postId = postId
                    )
                }

                if (commentToUpsert.parentId != null) {
                    upsertReplyUseCase(commentToUpsert)
                    fetchReplies(commentToUpsert.parentId)
                } else {
                    upsertCommentUseCase(commentToUpsert)
                    fetchComments(postId)
                }
                _uiState.update { it.copy(replyingTo = null, editingComment = null) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.localizedMessage) }
            }
        }
    }

    private fun loadProfile(requestedUserId: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, posts = emptyList(), recipes = emptyList()) }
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
                        isFollowing = isFollowing,
                        currentUserId = currentUserId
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

    private fun toggleLikePost(postId: String) {
        val post = _uiState.value.posts.find { it.id == postId } ?: return
        val isCurrentlyLiked = post.isLikedByMe
        viewModelScope.launch {
            try {
                if (isCurrentlyLiked) {
                    unlikePostUseCase(postId)
                } else {
                    likePostUseCase(postId)
                }
                _uiState.update { state ->
                    state.copy(
                        posts = state.posts.map {
                            if (it.id == postId) {
                                it.copy(
                                    isLikedByMe = !isCurrentlyLiked,
                                    likesCount = if (isCurrentlyLiked) it.likesCount - 1 else it.likesCount + 1
                                )
                            } else it
                        }
                    )
                }
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Failed to toggle like", e)
            }
        }
    }
}
