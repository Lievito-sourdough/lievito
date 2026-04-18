package com.lievito.app.feature_posts.domain.usecase

import com.lievito.app.feature_posts.domain.model.Comment
import com.lievito.app.feature_posts.domain.model.User
import com.lievito.app.feature_posts.domain.repository.PostRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.whenever

class GetRepliesUseCaseTest {

    @Mock
    private lateinit var repository: PostRepository

    private lateinit var getRepliesUseCase: GetRepliesUseCase

    @BeforeEach
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        getRepliesUseCase = GetRepliesUseCase(repository)
    }

    @Test
    fun `should return replies from repository`() = runTest {
        val commentId = "comment-1"
        val replies = listOf(
            Comment("reply-1", "Reply content", "", "", User("", "", "", ""), 0, 0, commentId, "post-1")
        )
        whenever(repository.fetchReplies(commentId)).thenReturn(replies)

        val result = getRepliesUseCase(commentId)

        assertEquals(replies, result)
    }
}
