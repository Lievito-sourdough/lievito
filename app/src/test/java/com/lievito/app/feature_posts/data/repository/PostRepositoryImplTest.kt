package com.lievito.app.feature_posts.data.repository

import android.content.Context
import com.lievito.app.feature_posts.data.network.dto.CreateCommentDto
import com.lievito.app.feature_posts.data.network.dto.CreatePostDto
import com.lievito.app.feature_posts.data.network.source.PostRemoteDataSource
import com.lievito.app.feature_posts.domain.model.createComment
import com.lievito.app.feature_posts.domain.model.createPost
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*

class PostRepositoryImplTest {
    private lateinit var context: Context
    private lateinit var remoteDataSource: PostRemoteDataSource
    private lateinit var repository: PostRepositoryImpl

    @BeforeEach
    fun setup() {
        context = mock()
        remoteDataSource = mock()
        repository = PostRepositoryImpl(context, remoteDataSource)
    }

    @Nested
    inner class FetchPostsTests {
        @Test
        fun `fetchPosts returns posts from remoteDataSource`() = runTest {
            val posts = listOf(createPost(id = "1"), createPost(id = "2"))
            whenever(remoteDataSource.getPosts()).thenReturn(posts)

            val result = repository.fetchPosts()

            assertEquals(2, result.size)
            verify(remoteDataSource).getPosts()
        }
    }

    @Nested
    inner class DetailedPostTests {
        @Test
        fun `fetchDetailedPost returns post and comments`() = runTest {
            val postId = "1"
            val post = createPost(id = postId)
            val comments = listOf(createComment(id = "c1", postId = postId))
            
            whenever(remoteDataSource.getPost(postId)).thenReturn(post)
            whenever(remoteDataSource.getComments(postId)).thenReturn(comments)

            val result = repository.fetchDetailedPost(postId)

            assertEquals(post, result.post)
            assertEquals(comments, result.comments)
            verify(remoteDataSource).getPost(postId)
            verify(remoteDataSource).getComments(postId)
        }
    }

    @Nested
    inner class PostOperationsTests {
        @Test
        fun `deletePost calls remoteDataSource`() = runTest {
            val postId = "1"
            repository.deletePost(postId)
            verify(remoteDataSource).deletePost(postId)
        }

        @Test
        fun `likePost calls remoteDataSource with userId`() = runTest {
            val postId = "1"
            val userId = "user-123"
            whenever(remoteDataSource.getCurrentUserId()).thenReturn(userId)

            repository.likePost(postId)

            verify(remoteDataSource).likePost(postId, userId)
        }

        @Test
        fun `unlikePost calls remoteDataSource with userId`() = runTest {
            val postId = "1"
            val userId = "user-123"
            whenever(remoteDataSource.getCurrentUserId()).thenReturn(userId)

            repository.unlikePost(postId)

            verify(remoteDataSource).unlikePost(postId, userId)
        }
    }

    @Nested
    inner class CommentOperationsTests {
        @Test
        fun `upsertComment calls remoteDataSource with CreateCommentDto`() = runTest {
            val comment = createComment(postId = "p1", content = "Hello")
            val userId = "user-1"
            whenever(remoteDataSource.getCurrentUserId()).thenReturn(userId)

            repository.upsertComment(comment)

            argumentCaptor<CreateCommentDto>().apply {
                verify(remoteDataSource).upsertComment(capture())
                assertEquals("p1", firstValue.postId)
                assertEquals(userId, firstValue.userId)
                assertEquals("Hello", firstValue.content)
            }
        }

        @Test
        fun `deleteComment calls remoteDataSource`() = runTest {
            val commentId = "c1"
            repository.deleteComment(commentId)
            verify(remoteDataSource).deleteComment(commentId)
        }

        @Test
        fun `fetchReplies returns comments from remoteDataSource`() = runTest {
            val commentId = "c1"
            val replies = listOf(createComment(id = "r1", parentId = commentId))
            whenever(remoteDataSource.getReplies(commentId)).thenReturn(replies)

            val result = repository.fetchReplies(commentId)

            assertEquals(replies, result)
            verify(remoteDataSource).getReplies(commentId)
        }

        @Test
        fun `upsertReply calls remoteDataSource with CreateCommentDto containing parentId`() = runTest {
            val reply = createComment(postId = "p1", parentId = "c1", content = "Reply")
            val userId = "user-1"
            whenever(remoteDataSource.getCurrentUserId()).thenReturn(userId)

            repository.upsertReply(reply)

            argumentCaptor<CreateCommentDto>().apply {
                verify(remoteDataSource).upsertReply(capture())
                assertEquals("c1", firstValue.parentId)
                assertEquals("p1", firstValue.postId)
                assertEquals(userId, firstValue.userId)
                assertEquals("Reply", firstValue.content)
            }
        }
    }
}
