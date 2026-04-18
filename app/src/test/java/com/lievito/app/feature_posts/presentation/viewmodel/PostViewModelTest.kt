package com.lievito.app.feature_posts.presentation.viewmodel

import com.lievito.app.feature_posts.domain.model.DetailedPost
import com.lievito.app.feature_posts.domain.model.createComment
import com.lievito.app.feature_posts.domain.model.createPost
import com.lievito.app.feature_posts.domain.repository.PostRepository
import com.lievito.app.feature_posts.domain.usecase.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*

@OptIn(ExperimentalCoroutinesApi::class)
class PostViewModelTest {

    private lateinit var viewModel: PostViewModel
    private lateinit var getPostsUseCase: GetPostsUseCase
    private lateinit var getDetailedPostUseCase: GetDetailedPostUseCase
    private lateinit var getRepliesUseCase: GetRepliesUseCase
    private lateinit var upsertCommentUseCase: UpsertCommentUseCase
    private lateinit var upsertReplyUseCase: UpsertReplyUseCase
    private lateinit var likePostUseCase: LikePostUseCase
    private lateinit var unlikePostUseCase: UnlikePostUseCase
    private lateinit var likeCommentUseCase: LikeCommentUseCase
    private lateinit var unlikeCommentUseCase: UnlikeCommentUseCase
    private lateinit var deleteCommentUseCase: DeleteCommentUseCase
    private lateinit var repository: PostRepository

    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        
        repository = mock()
        getPostsUseCase = GetPostsUseCase(repository)
        getDetailedPostUseCase = GetDetailedPostUseCase(repository)
        getRepliesUseCase = GetRepliesUseCase(repository)
        upsertCommentUseCase = UpsertCommentUseCase(repository)
        upsertReplyUseCase = UpsertReplyUseCase(repository)

        likePostUseCase = LikePostUseCase(repository)
        unlikePostUseCase = UnlikePostUseCase(repository)
        likeCommentUseCase = LikeCommentUseCase(repository)
        unlikeCommentUseCase = UnlikeCommentUseCase(repository)
        deleteCommentUseCase = DeleteCommentUseCase(repository)

        // Default behavior to avoid NPE during init
        runTest {
            whenever(repository.fetchPosts()).thenReturn(emptyList())
            whenever(repository.getCurrentUserId()).thenReturn("user-1")
        }

        viewModel = PostViewModel(
            getPostsUseCase,
            getDetailedPostUseCase,
            getRepliesUseCase,
            upsertCommentUseCase,
            upsertReplyUseCase,
            deleteCommentUseCase,
            likePostUseCase,
            unlikePostUseCase,
            likeCommentUseCase,
            unlikeCommentUseCase
        )
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initialization fetches posts and current user id`() = runTest {
        verify(repository).fetchPosts()
        verify(repository).getCurrentUserId()
        assertEquals("user-1", viewModel.uiState.value.currentUserId)
    }

    @Test
    fun `fetchPosts updates uiState with sorted posts`() = runTest {
        val posts = listOf(
            createPost(id = "1", createdAt = "2023-10-27T10:00:00Z"),
            createPost(id = "2", createdAt = "2023-10-27T11:00:00Z")
        )
        whenever(repository.fetchPosts()).thenReturn(posts)

        viewModel.fetchPosts()

        val uiState = viewModel.uiState.value
        assertEquals(2, uiState.posts.size)
        // Default sort is NEWEST
        assertEquals("2", uiState.posts[0].id)
        assertEquals("1", uiState.posts[1].id)
    }

    @Test
    fun `onSortOrderChange triggers fetchPosts with new order`() = runTest {
        val posts = listOf(
            createPost(id = "1", likesCount = 10),
            createPost(id = "2", likesCount = 20)
        )
        whenever(repository.fetchPosts()).thenReturn(posts)

        viewModel.onSortOrderChange(PostSortOrder.POPULAR)

        val uiState = viewModel.uiState.value
        assertEquals(PostSortOrder.POPULAR, uiState.sortOrder)
        assertEquals("2", uiState.posts[0].id)
        assertEquals("1", uiState.posts[1].id)
    }

    @Test
    fun `selectPost updates selectedPost and fetches comments`() = runTest {
        val post = createPost(id = "post-1")
        val comments = listOf(createComment(id = "c1", postId = "post-1"))
        whenever(repository.fetchDetailedPost("post-1")).thenReturn(DetailedPost(post, comments))

        viewModel.selectPost(post)

        assertEquals(post, viewModel.uiState.value.selectedPost)
        assertEquals(1, viewModel.uiState.value.comments.size)
        assertEquals("c1", viewModel.uiState.value.comments[0].comment.id)
    }

    @Test
    fun `toggleLikePost calls likePostUseCase when not liked`() = runTest {
        val post = createPost(id = "1", isLikedByMe = false)
        whenever(repository.fetchPosts()).thenReturn(listOf(post))
        viewModel.fetchPosts()

        viewModel.toggleLikePost("1")

        verify(repository).likePost("1")
    }

    @Test
    fun `toggleLikePost calls unlikePostUseCase when already liked`() = runTest {
        val post = createPost(id = "1", isLikedByMe = true)
        whenever(repository.fetchPosts()).thenReturn(listOf(post))
        viewModel.fetchPosts()

        viewModel.toggleLikePost("1")

        verify(repository).unlikePost("1")
    }

    @Test
    fun `submitCommentOrReply calls upsertCommentUseCase when not replying`() = runTest {
        val post = createPost(id = "p1")
        viewModel.selectPost(post)
        
        viewModel.submitCommentOrReply("New Comment")

        verify(repository).upsertComment(any())
    }

    @Test
    fun `submitCommentOrReply calls upsertReplyUseCase when replying to a comment`() = runTest {
        val post = createPost(id = "p1")
        val parentComment = createComment(id = "c1")
        viewModel.selectPost(post)
        viewModel.setReplyingTo(parentComment)
        
        viewModel.submitCommentOrReply("My Reply")

        verify(repository).upsertReply(any())
        assertNull(viewModel.uiState.value.replyingTo)
    }
}
