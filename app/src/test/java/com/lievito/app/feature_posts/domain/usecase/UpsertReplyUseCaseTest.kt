package com.lievito.app.feature_posts.domain.usecase

import com.lievito.app.feature_posts.domain.model.Comment
import com.lievito.app.feature_posts.domain.model.User
import com.lievito.app.feature_posts.domain.repository.PostRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.verify

class UpsertReplyUseCaseTest {

    @Mock
    private lateinit var repository: PostRepository

    private lateinit var upsertReplyUseCase: UpsertReplyUseCase

    @BeforeEach
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        upsertReplyUseCase = UpsertReplyUseCase(repository)
    }

    @Test
    fun `when id is empty, should call repository upsertReply (create)`() = runTest {
        val reply = Comment(
            id = "",
            content = "New Reply",
            createdAt = "",
            updatedAt = "",
            author = User("", "", "", ""),
            repliesCount = 0,
            likes = 0,
            parentId = "comment-1",
            postId = "post-1"
        )

        upsertReplyUseCase(reply)

        verify(repository).upsertReply(reply)
    }

    @Test
    fun `when id is present, should call repository upsertReply (update)`() = runTest {
        val reply = Comment(
            id = "reply-123",
            content = "Updated Reply",
            createdAt = "2023-01-01",
            updatedAt = "2023-01-01",
            author = User("author-1", "Author", "", ""),
            repliesCount = 0,
            likes = 0,
            parentId = "comment-1",
            postId = "post-1"
        )

        upsertReplyUseCase(reply)

        verify(repository).upsertReply(reply)
    }
}
