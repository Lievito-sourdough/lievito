package com.lievito.app.feature_profile.presentation.contract

import com.lievito.app.feature_posts.domain.model.Comment
import com.lievito.app.feature_posts.domain.model.Post
import com.lievito.app.feature_profile.domain.model.Profile
import com.lievito.app.feature_recipe.domain.model.Recipe
import com.lievito.app.feature_posts.presentation.viewmodel.CommentWithReplies

/**
 * UI State for ProfileScreen.
 */
data class ProfileUiState(
    val profile: Profile? = null,
    val posts: List<Post> = emptyList(),
    val recipes: List<Recipe> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isMyProfile: Boolean = false,
    val isFollowing: Boolean = false,
    val activeTab: ProfileTab = ProfileTab.POSTS,
    val selectedPost: Post? = null,
    val comments: List<CommentWithReplies> = emptyList(),
    val isCommentsLoading: Boolean = false,
    val replyingTo: Comment? = null,
    val editingComment: Comment? = null,
    val currentUserId: String? = null
)

enum class ProfileTab {
    POSTS, RECIPES
}

/**
 * User events for ProfileScreen.
 */
sealed class ProfileEvent {
    data class LoadProfile(val userId: String?) : ProfileEvent()
    data object OnEditProfileClick : ProfileEvent()
    data object OnFollowClick : ProfileEvent()
    data object OnUnfollowClick : ProfileEvent()
    data class OnTabSelected(val tab: ProfileTab) : ProfileEvent()
    data object OnSettingsClick : ProfileEvent()
    data object OnSearchClick : ProfileEvent()
    data object OnBackClick : ProfileEvent()
    data object OnRefresh : ProfileEvent()
    data object OnLogoutClick : ProfileEvent()

    data class OnLikePost(val postId: String) : ProfileEvent()
    data class OnCommentClick(val postId: String) : ProfileEvent()
    data class OnDismissComments(val unit: Unit = Unit) : ProfileEvent()
    data class OnLikeComment(val commentId: String) : ProfileEvent()
    data class OnToggleReplies(val commentId: String) : ProfileEvent()
    data class OnReplyClick(val comment: Comment?) : ProfileEvent()
    data class OnEditComment(val comment: Comment?) : ProfileEvent()
    data class OnDeleteComment(val commentId: String) : ProfileEvent()
    data class OnSendComment(val content: String) : ProfileEvent()
    data class OnRecipeClick(val recipeId: String) : ProfileEvent()
}

/**
 * Side effects/intents for ProfileScreen.
 */
sealed class ProfileIntent {
    data object NavigateBack : ProfileIntent()
    data object NavigateToEditProfile : ProfileIntent()
    data object NavigateToSettings : ProfileIntent()
    data object NavigateToSearch : ProfileIntent()
    data class NavigateToRecipeDetail(val recipeId: String) : ProfileIntent()
    data class NavigateToPostDetail(val postId: String) : ProfileIntent()
}
