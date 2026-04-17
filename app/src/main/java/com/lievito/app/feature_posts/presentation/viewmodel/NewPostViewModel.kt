package com.lievito.app.feature_posts.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.feature_posts.domain.model.Post
import com.lievito.app.feature_posts.domain.model.User
import com.lievito.app.feature_posts.domain.usecase.DeletePostUseCase
import com.lievito.app.feature_posts.domain.usecase.GetDetailedPostUseCase
import com.lievito.app.feature_posts.domain.usecase.UpsertPostUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


data class NewPostState(
    val isLoading: Boolean = false,
    val isUploading: Boolean = false,
    val error: String? = null,
    val post: Post = Post(
        id = "",
        title = "",
        content = "",
        createdAt = "",
        updatedAt = "",
        author = User("", "", "", ""),
        commentsCount = 0,
        likesCount = 0,
        images = emptyList()
    ),
    val isNewPost: Boolean = true,
    val isSuccess: Boolean = false
)

@HiltViewModel
class NewPostViewModel @Inject constructor(
    private val upsertPostUseCase: UpsertPostUseCase,
    private val deletePostUseCase: DeletePostUseCase,
    private val getDetailedPostUseCase: GetDetailedPostUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val _uiState = MutableStateFlow(NewPostState())
    val uiState: StateFlow<NewPostState> = _uiState.asStateFlow()

    init {
        savedStateHandle.get<String>("postId")?.let { postId ->
            loadPost(postId)
        }
    }

    private fun loadPost(postId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val detailedPost = getDetailedPostUseCase(postId)
                _uiState.update {
                    it.copy(
                        post = detailedPost.post,
                        isNewPost = false,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            }
        }
    }

    fun onTitleChange(title: String) {
        _uiState.update { it.copy(post = it.post.copy(title = title)) }
    }

    fun onContentChange(content: String) {
        _uiState.update { it.copy(post = it.post.copy(content = content)) }
    }

    fun addImages(uris: List<String>) {
        _uiState.update { it.copy(post = it.post.copy(images = it.post.images + uris)) }
    }

    fun replaceImage(index: Int, uri: String) {
        _uiState.update {
            val images = it.post.images.toMutableList()
            if (index in images.indices) {
                images[index] = uri
            }
            it.copy(post = it.post.copy(images = images))
        }
    }

    fun removeImage(index: Int) {
        _uiState.update {
            val newImages = it.post.images.toMutableList().apply { removeAt(index) }
            it.copy(post = it.post.copy(images = newImages))
        }
    }

    fun moveImage(from: Int, to: Int) {
        if (from == to) return
        _uiState.update { state ->
            val images = state.post.images
            if (from !in images.indices || to !in images.indices) return@update state
            val newImages = images.toMutableList().apply {
                val item = removeAt(from)
                add(to, item)
            }
            state.copy(post = state.post.copy(images = newImages))
        }
    }

    fun savePost() {
        viewModelScope.launch {
            _uiState.update { it.copy(isUploading = true, error = null) }
            try {
                upsertPostUseCase(_uiState.value.post)
                _uiState.update { it.copy(isUploading = false, isSuccess = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message, isUploading = false) }
            }
        }
    }

    fun deletePost() {
        val postId = _uiState.value.post.id
        if (postId.isEmpty()) {
            _uiState.update { it.copy(error = "Cannot delete a post without an ID") }
            return
        }
        
        viewModelScope.launch {
            _uiState.update { it.copy(isUploading = true, error = null) }
            try {
                deletePostUseCase(postId)
                _uiState.update { it.copy(isUploading = false, isSuccess = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Unknown error occurred", isUploading = false) }
            }
        }
    }

    fun resetSuccess() {
        _uiState.update { it.copy(isSuccess = false) }
    }

    fun setPost(post: Post) {
        _uiState.update { it.copy(post = post, isNewPost = false, isLoading = false) }
    }
}
