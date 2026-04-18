package com.lievito.app.feature_posts.domain.usecase

import com.lievito.app.feature_posts.domain.model.Post
import com.lievito.app.feature_posts.domain.model.User
import com.lievito.app.feature_posts.domain.repository.PostRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.whenever

class GetPostsUseCaseTest {

    @Mock
    private lateinit var repository: PostRepository

    private lateinit var getPostsUseCase: GetPostsUseCase

    @BeforeEach
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        getPostsUseCase = GetPostsUseCase(repository)
    }

    @Test
    fun `should return posts from repository`() = runTest {
        val posts = listOf(
            Post("1", "Title", "Content", "", "", User("", "", "", ""), 0, 0, emptyList())
        )
        whenever(repository.fetchPosts()).thenReturn(posts)

        val result = getPostsUseCase()

        assertEquals(posts, result)
    }
}
