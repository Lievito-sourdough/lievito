package com.lievito.app.feature_posts.domain.usecase

import com.lievito.app.feature_posts.domain.model.Post
import com.lievito.app.feature_posts.domain.model.User
import com.lievito.app.feature_posts.domain.repository.PostRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.verify

class UpsertPostUseCaseTest {

    @Mock
    private lateinit var repository: PostRepository

    private lateinit var upsertPostUseCase: UpsertPostUseCase

    @BeforeEach
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        upsertPostUseCase = UpsertPostUseCase(repository)
    }

    @Test
    fun `when id is empty, should call repository upsertPost (create logic)`() = runTest {
        val post = Post(
            id = "",
            title = "New Post",
            content = "Content",
            createdAt = "",
            updatedAt = "",
            author = User("", "", "", ""),
            commentsCount = 0,
            likesCount = 0,
            images = emptyList()
        )

        upsertPostUseCase(post)

        verify(repository).upsertPost(post)
    }

    @Test
    fun `when id is present, should call repository upsertPost (update logic)`() = runTest {
        val post = Post(
            id = "post-123",
            title = "Updated Title",
            content = "Updated Content",
            createdAt = "2023-01-01",
            updatedAt = "2023-01-01",
            author = User("author-1", "Author", "", ""),
            commentsCount = 5,
            likesCount = 10,
            images = emptyList()
        )

        upsertPostUseCase(post)

        verify(repository).upsertPost(post)
    }
}
