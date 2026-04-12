package com.lievito.app.feature_posts.presentation.viewmodel

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.feature_posts.domain.model.Comment
import com.lievito.app.feature_posts.domain.model.Post
import com.lievito.app.feature_posts.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PostTestViewModel @Inject constructor(
    private val getPostsUseCase: GetPostsUseCase,
    private val getDetailedPostUseCase: GetDetailedPostUseCase,
    private val getRepliesUseCase: GetRepliesUseCase,
    private val createCommentUseCase: CreateCommentUseCase,
    private val createReplyUseCase: CreateReplyUseCase,
    private val likePostUseCase: LikePostUseCase,
    private val likeCommentUseCase: LikeCommentUseCase
) : ViewModel() {

    private val _state = mutableStateOf(PostTestState())
    val state: State<PostTestState> = _state

    init {
        fetchPosts()
    }

    fun fetchPosts() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                val posts = getPostsUseCase()
                Log.d("", posts.toString())
                _state.value = _state.value.copy(posts = posts, isLoading = false)
            } catch (e: Exception) {
                Log.e("PostTestViewModel", "Error fetching posts", e)
                e.printStackTrace()
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.localizedMessage ?: "Unknown error: ${e.javaClass.simpleName}"
                )
            }
        }
    }

    fun fetchComments(postId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isCommentsLoading = true)
            try {
                val detailedPost = getDetailedPostUseCase(postId)
                _state.value = _state.value.copy(
                    comments = detailedPost.comments,
                    selectedPostId = postId,
                    isCommentsLoading = false
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isCommentsLoading = false,
                    error = e.localizedMessage
                )
            }
        }
    }

    fun fetchReplies(commentId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isRepliesLoading = true)
            try {
                val replies = getRepliesUseCase(commentId)
                _state.value = _state.value.copy(
                    replies = replies,
                    selectedCommentId = commentId,
                    isRepliesLoading = false
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isRepliesLoading = false,
                    error = e.localizedMessage
                )
            }
        }
    }

    fun createComment(postId: String, content: String) {
        viewModelScope.launch {
            try {
                createCommentUseCase(postId, content)
                fetchComments(postId) // Refresh
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.localizedMessage)
            }
        }
    }

    fun createReply(commentId: String, content: String) {
        viewModelScope.launch {
            try {
                val parentComment = _state.value.comments.find { it.id == commentId }
                    ?: _state.value.replies.find { it.id == commentId }
                
                val postId = parentComment?.postId ?: return@launch
                
                createReplyUseCase(commentId, postId, content)
                fetchReplies(commentId) // Refresh
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.localizedMessage)
            }
        }
    }

    fun clearReplies() {
        _state.value = _state.value.copy(replies = emptyList(), selectedCommentId = null)
    }

    fun likePost(postId: String) {
        viewModelScope.launch {
            try {
                likePostUseCase(postId)
                fetchPosts() // Refresh to show updated like count if applicable
            } catch (e: Exception) {
                Log.e("PostTestViewModel", "Error liking post", e)
                _state.value = _state.value.copy(error = e.localizedMessage)
            }
        }
    }

    fun likeComment(commentId: String) {
        viewModelScope.launch {
            try {
                likeCommentUseCase(commentId)
                _state.value.selectedPostId?.let { fetchComments(it) } // Refresh comments
            } catch (e: Exception) {
                Log.e("PostTestViewModel", "Error liking post", e)
                _state.value = _state.value.copy(error = e.localizedMessage)
            }
        }
    }
}

data class PostTestState(
    val posts: List<Post> = emptyList(),
    val comments: List<Comment> = emptyList(),
    val replies: List<Comment> = emptyList(),
    val selectedPostId: String? = null,
    val selectedCommentId: String? = null,
    val isLoading: Boolean = false,
    val isCommentsLoading: Boolean = false,
    val isRepliesLoading: Boolean = false,
    val error: String? = null
)
