package com.lievito.app.feature_posts.domain.usecase

import com.lievito.app.feature_posts.domain.model.DetailedPost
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

class GetDetailedPostUseCaseTest {

    @Mock
    private lateinit var repository: PostRepository

    private lateinit var getDetailedPostUseCase: GetDetailedPostUseCase

    @BeforeEach
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        getDetailedPostUseCase = GetDetailedPostUseCase(repository)
    }

    @Test
    fun `should return detailed post from repository`() = runTest {
        val postId = "post-1"
        val detailedPost = DetailedPost(
            post = Post(postId, "Title", "Content", "", "", User("", "", "", ""), 0, 0, emptyList()),
            comments = emptyList()
        )
        whenever(repository.fetchDetailedPost(postId)).thenReturn(detailedPost)

        val result = getDetailedPostUseCase(postId)

        assertEquals(detailedPost, result)
    }
}
