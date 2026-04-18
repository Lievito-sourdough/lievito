package com.lievito.app.feature_posts.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.lievito.app.feature_posts.domain.model.DetailedPost
import com.lievito.app.feature_posts.domain.model.Post
import com.lievito.app.feature_posts.domain.model.User
import com.lievito.app.feature_posts.domain.usecase.DeletePostUseCase
import com.lievito.app.feature_posts.domain.usecase.GetDetailedPostUseCase
import com.lievito.app.feature_posts.domain.usecase.UpsertPostUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.*

@OptIn(ExperimentalCoroutinesApi::class)
class NewPostViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Mock
    private lateinit var upsertPostUseCase: UpsertPostUseCase
    @Mock
    private lateinit var deletePostUseCase: DeletePostUseCase
    @Mock
    private lateinit var getDetailedPostUseCase: GetDetailedPostUseCase

    private lateinit var viewModel: NewPostViewModel

    @BeforeEach
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is correct for new post`() {
        viewModel = NewPostViewModel(
            upsertPostUseCase,
            deletePostUseCase,
            getDetailedPostUseCase,
            SavedStateHandle()
        )

        val state = viewModel.uiState.value
        assertTrue(state.isNewPost)
        assertEquals("", state.post.id)
        assertFalse(state.isLoading)
    }

    @Test
    fun `loadPost updates state correctly`() = runTest {
        val postId = "123"
        val post = Post(postId, "Title", "Content", "", "", User("", "", "", ""), 0, 0, emptyList())
        val detailedPost = DetailedPost(post, emptyList())
        
        whenever(getDetailedPostUseCase(postId)).thenReturn(detailedPost)

        viewModel = NewPostViewModel(
            upsertPostUseCase,
            deletePostUseCase,
            getDetailedPostUseCase,
            SavedStateHandle(mapOf("postId" to postId))
        )

        // Wait for init block loadPost to finish
        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(post, state.post)
        assertFalse(state.isNewPost)
        assertFalse(state.isLoading)
    }

    @Test
    fun `savePost calls upsertPostUseCase and updates success state`() = runTest {
        viewModel = NewPostViewModel(
            upsertPostUseCase,
            deletePostUseCase,
            getDetailedPostUseCase,
            SavedStateHandle()
        )

        viewModel.onTitleChange("Test Title")
        viewModel.savePost()

        testScheduler.advanceUntilIdle()

        verify(upsertPostUseCase).invoke(any())
        assertTrue(viewModel.uiState.value.isSuccess)
    }

    @Test
    fun `addImages updates images in post`() {
        viewModel = NewPostViewModel(
            upsertPostUseCase,
            deletePostUseCase,
            getDetailedPostUseCase,
            SavedStateHandle()
        )

        val uris = listOf("uri1", "uri2")
        viewModel.addImages(uris)

        assertEquals(uris, viewModel.uiState.value.post.images)
    }

    @Test
    fun `removeImage updates images in post`() {
        viewModel = NewPostViewModel(
            upsertPostUseCase,
            deletePostUseCase,
            getDetailedPostUseCase,
            SavedStateHandle()
        )

        viewModel.addImages(listOf("uri1", "uri2"))
        viewModel.removeImage(0)

        assertEquals(listOf("uri2"), viewModel.uiState.value.post.images)
    }

    @Test
    fun `deletePost calls deletePostUseCase and updates success state`() = runTest {
        val postId = "123"
        val post = Post(postId, "Title", "Content", "", "", User("", "", "", ""), 0, 0, emptyList())
        
        viewModel = NewPostViewModel(
            upsertPostUseCase,
            deletePostUseCase,
            getDetailedPostUseCase,
            SavedStateHandle()
        )
        viewModel.setPost(post)

        viewModel.deletePost()

        testScheduler.advanceUntilIdle()

        verify(deletePostUseCase).invoke(postId)
        assertTrue(viewModel.uiState.value.isSuccess)
    }
}
