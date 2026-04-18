package com.lievito.app.feature_posts.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.feature_posts.domain.model.Comment
import com.lievito.app.feature_posts.domain.model.Post
import com.lievito.app.feature_posts.domain.model.User
import com.lievito.app.feature_posts.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PostUiState(
    val posts: List<Post> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedPost: Post? = null,
    val comments: List<CommentWithReplies> = emptyList(),
    val isCommentsLoading: Boolean = false,
    val replyingTo: Comment? = null,
    val editingComment: Comment? = null,
    val currentUserId: String? = null,
    val sortOrder: PostSortOrder = PostSortOrder.NEWEST
)

enum class PostSortOrder {
    NEWEST, POPULAR
}

data class CommentWithReplies(
    val comment: Comment,
    val replies: List<Comment> = emptyList(),
    val isExpanded: Boolean = false,
    val isLoadingReplies: Boolean = false
)

@HiltViewModel
class PostViewModel @Inject constructor(
    private val getPostsUseCase: GetPostsUseCase,
    private val getDetailedPostUseCase: GetDetailedPostUseCase,
    private val getRepliesUseCase: GetRepliesUseCase,
    private val upsertCommentUseCase: UpsertCommentUseCase,
    private val upsertReplyUseCase: UpsertReplyUseCase,
    private val deleteCommentUseCase: DeleteCommentUseCase,
    private val likePostUseCase: LikePostUseCase,
    private val unlikePostUseCase: UnlikePostUseCase,
    private val likeCommentUseCase: LikeCommentUseCase,
    private val unlikeCommentUseCase: UnlikeCommentUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PostUiState())
    val uiState: StateFlow<PostUiState> = _uiState.asStateFlow()

    init {
        fetchPosts()
        fetchCurrentUserId()
    }

    private fun fetchCurrentUserId() {
        viewModelScope.launch {
            try {
                val userId = getPostsUseCase.repository.getCurrentUserId()
                _uiState.update { it.copy(currentUserId = userId) }
            } catch (e: Exception) {
                Log.e("PostViewModel", "Error fetching user id", e)
            }
        }
    }

    fun fetchPosts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val posts = getPostsUseCase()
                val sortedPosts = when (_uiState.value.sortOrder) {
                    PostSortOrder.NEWEST -> posts.sortedByDescending { it.createdAt }
                    PostSortOrder.POPULAR -> posts.sortedWith(
                        compareByDescending<Post> { it.likesCount }
                            .thenByDescending { it.createdAt }
                    )
                }
                _uiState.update { it.copy(posts = sortedPosts, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.localizedMessage) }
            }
        }
    }

    fun onSortOrderChange(sortOrder: PostSortOrder) {
        if (_uiState.value.sortOrder == sortOrder) return
        _uiState.update { it.copy(sortOrder = sortOrder) }
        fetchPosts()
    }

    fun selectPost(post: Post?) {
        _uiState.update { it.copy(selectedPost = post, comments = emptyList()) }
        if (post != null) {
            fetchComments(post.id)
        }
    }

    private fun fetchComments(postId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCommentsLoading = true) }
            try {
                val detailedPost = getDetailedPostUseCase(postId)
                val currentComments = _uiState.value.comments
                val commentsWithReplies = detailedPost.comments.map { newComment ->
                    val existing = currentComments.find { it.comment.id == newComment.id }
                    CommentWithReplies(
                        comment = newComment,
                        replies = existing?.replies ?: emptyList(),
                        isExpanded = existing?.isExpanded ?: false,
                        isLoadingReplies = existing?.isLoadingReplies ?: false
                    )
                }.sortedBy { it.comment.createdAt }
                _uiState.update { it.copy(comments = commentsWithReplies, isCommentsLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isCommentsLoading = false, error = e.localizedMessage) }
            }
        }
    }

    fun toggleReplies(commentId: String) {
        val currentComments = _uiState.value.comments
        val commentIndex = currentComments.indexOfFirst { it.comment.id == commentId }
        if (commentIndex == -1) return

        val commentWithReplies = currentComments[commentIndex]
        val isExpanding = !commentWithReplies.isExpanded

        if (isExpanding && commentWithReplies.comment.repliesCount > 0) {
            // Always refresh when expanding to get latest likes/content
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

    fun toggleLikePost(postId: String) {
        val post = _uiState.value.posts.find { it.id == postId }?: _uiState.value.selectedPost
        ?: return

        viewModelScope.launch {
            try {
                if (post.isLikedByMe) {
                    unlikePostUseCase(postId)
                } else {
                    likePostUseCase(postId)
                }

                // Refresh specific post in list to get new like count
                fetchPosts()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.localizedMessage) }
            }
        }
    }

    fun likeComment(commentId: String) {
        val state = _uiState.value

        // Find the comment in top-level or replies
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
                val state = _uiState.value
                
                // If it's a top-level comment, refresh all comments (preserving state)
                val isTopLevel = state.comments.any { it.comment.id == commentId }
                if (isTopLevel) {
                    state.selectedPost?.id?.let { fetchComments(it) }
                } else {
                    // If it's a reply, find parent and refresh its replies
                    val parent = state.comments.find { parent -> 
                        parent.replies.any { it.id == commentId }
                    }
                    if (parent != null) {
                        fetchReplies(parent.comment.id)
                    } else {
                        // If we can't find the parent in memory, just refresh the whole post's comments
                        state.selectedPost?.id?.let { fetchComments(it) }
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.localizedMessage) }
            }
        }
    }

    fun setReplyingTo(comment: Comment?) {
        _uiState.update { it.copy(replyingTo = comment, editingComment = null) }
    }

    fun setEditingComment(comment: Comment?) {
        _uiState.update { it.copy(editingComment = comment, replyingTo = null) }
    }

    fun deleteComment(commentId: String) {
        val state = _uiState.value
        val postId = state.selectedPost?.id ?: return

        viewModelScope.launch {
            try {
                deleteCommentUseCase(commentId)
                
                // Refresh comments
                fetchComments(postId)
                
                // If it was a reply, we might want to refresh replies of parent
                // For simplicity, fetchComments(postId) might be enough if it returns the full tree
                // But fetchComments currently doesn't fetch replies unless toggled.
                // If we want to be precise:
                val parent = state.comments.find { parent ->
                    parent.replies.any { it.id == commentId }
                }
                if (parent != null) {
                    fetchReplies(parent.comment.id)
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.localizedMessage) }
            }
        }
    }

    fun submitCommentOrReply(content: String) {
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
}
