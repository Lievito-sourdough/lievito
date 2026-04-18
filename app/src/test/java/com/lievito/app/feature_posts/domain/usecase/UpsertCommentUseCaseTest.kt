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

class UpsertCommentUseCaseTest {

    @Mock
    private lateinit var repository: PostRepository

    private lateinit var upsertCommentUseCase: UpsertCommentUseCase

    @BeforeEach
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        upsertCommentUseCase = UpsertCommentUseCase(repository)
    }

    @Test
    fun `when id is empty, should call repository upsertComment (create)`() = runTest {
        val comment = Comment(
            id = "",
            content = "New Comment",
            createdAt = "",
            updatedAt = "",
            author = User("", "", "", ""),
            repliesCount = 0,
            likes = 0,
            parentId = null,
            postId = "post-1"
        )

        upsertCommentUseCase(comment)

        verify(repository).upsertComment(comment)
    }

    @Test
    fun `when id is present, should call repository upsertComment (update)`() = runTest {
        val comment = Comment(
            id = "comment-123",
            content = "Updated Comment",
            createdAt = "2023-01-01",
            updatedAt = "2023-01-01",
            author = User("author-1", "Author", "", ""),
            repliesCount = 0,
            likes = 0,
            parentId = null,
            postId = "post-1"
        )

        upsertCommentUseCase(comment)

        verify(repository).upsertComment(comment)
    }
}
