package com.lievito.app.feature_posts.data.repository

import android.content.Context
import androidx.core.net.toUri
import com.lievito.app.feature_posts.data.mapper.toCreateDto
import com.lievito.app.feature_posts.data.network.dto.CreateCommentDto
import com.lievito.app.feature_posts.data.network.source.PostRemoteDataSource
import com.lievito.app.feature_posts.domain.model.Comment
import com.lievito.app.feature_posts.domain.model.DetailedPost
import com.lievito.app.feature_posts.domain.model.Post
import com.lievito.app.feature_posts.domain.repository.PostRepository
import java.util.UUID

class PostRepositoryImpl (
    private val context: Context,
    private val remoteDataSource: PostRemoteDataSource
) : PostRepository {
    override suspend fun fetchPosts(): List<Post> {
        // Log.d("PostRepositoryImpl", "Fetching posts")
        val posts = remoteDataSource.getPosts()
        // Log.d("PostRepositoryImpl", "Posts from remote: $posts")
        return posts
    }

    override suspend fun fetchPostsByUser(userId: String): List<Post> {
        return remoteDataSource.getPostsByUser(userId)
    }

    override suspend fun getCurrentUserId(): String? {
        return remoteDataSource.getCurrentUserId()
    }

    override suspend fun fetchDetailedPost(postId: String): DetailedPost {
        val postDto = remoteDataSource.getPost(postId)
        val comments = remoteDataSource.getComments(postId)
        return DetailedPost(
            post = postDto,
            comments = comments
        )
    }

    override suspend fun upsertPost(post: Post) {
        val userId = remoteDataSource.getCurrentUserId() ?: throw Exception("User not authenticated")

        var postId = post.id
        if (postId.isEmpty()) {
            postId = UUID.randomUUID().toString()
        }

        val updatedImages = post.images.map { imageUri ->
            if (imageUri.startsWith("content://") || imageUri.startsWith("file://")) {
                val imageId = UUID.randomUUID().toString()
                val byteArray = getByteArrayFromUri(context, imageUri) ?: return@map imageUri
                remoteDataSource.uploadImage(postId, imageId, byteArray)
            } else {
                imageUri
            }
        }

        val updatedPost = post.copy(id = postId, images = updatedImages)
        remoteDataSource.upsertPost(updatedPost.toCreateDto().copy(userId = userId))
    }

    private fun getByteArrayFromUri(context: Context, uriString: String): ByteArray? {
        return try {
            val uri = uriString.toUri()
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun deletePost(postId: String) {
        remoteDataSource.deletePost(postId)
    }

    override suspend fun fetchReplies(commentId: String): List<Comment> {
        return remoteDataSource.getReplies(commentId)
    }

    override suspend fun upsertComment(comment: Comment) {
        val userId = remoteDataSource.getCurrentUserId() ?: throw Exception("User not authenticated")
        val commentCreateDto = CreateCommentDto(
            id = comment.id.ifEmpty { null },
            postId = comment.postId,
            userId = userId,
            content = comment.content,
        )
        remoteDataSource.upsertComment(commentCreateDto)
    }

    override suspend fun deleteComment(commentId: String) {
        remoteDataSource.deleteComment(commentId)
    }

    override suspend fun upsertReply(reply: Comment) {
        val userId = remoteDataSource.getCurrentUserId() ?: throw Exception("User not authenticated")
        val replyCreateDto = CreateCommentDto(
            id = reply.id.ifEmpty { null },
            parentId = reply.parentId,
            userId = userId,
            content = reply.content,
            postId = reply.postId,
        )
        remoteDataSource.upsertReply(replyCreateDto)
    }

    override suspend fun likePost(postId: String) {
        val userId = remoteDataSource.getCurrentUserId() ?: throw Exception("User not authenticated")
        remoteDataSource.likePost(
            postId = postId,
            userId = userId
        )
    }

    override suspend fun unlikePost(postId: String) {
        val userId = remoteDataSource.getCurrentUserId() ?: throw Exception("User not authenticated")
        remoteDataSource.unlikePost(
            postId = postId,
            userId = userId
        )
    }

    override suspend fun likeComment(commentId: String) {
        val userId = remoteDataSource.getCurrentUserId() ?: throw Exception("User not authenticated")
        remoteDataSource.likeComment(
            commentId = commentId,
            userId = userId
        )
    }

    override suspend fun unlikeComment(commentId: String) {
        val userId = remoteDataSource.getCurrentUserId() ?: throw Exception("User not authenticated")
        remoteDataSource.unlikeComment(
            commentId = commentId,
            userId = userId
        )
    }
}
