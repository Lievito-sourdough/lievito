package com.lievito.app.feature_posts.data.repository

import android.util.Log
import com.lievito.app.feature_posts.data.mapper.toDomain
import com.lievito.app.feature_posts.data.network.dto.*
import com.lievito.app.feature_posts.data.network.source.PostRemoteDataSource
import com.lievito.app.feature_posts.domain.model.Comment
import com.lievito.app.feature_posts.domain.model.DetailedPost
import com.lievito.app.feature_posts.domain.model.Post
import com.lievito.app.feature_posts.domain.repository.PostRepository

class PostRepositoryImpl (
    private val remoteDataSource: PostRemoteDataSource
) : PostRepository {
    override suspend fun fetchPosts(): List<Post> {
        // Log.d("PostRepositoryImpl", "Fetching posts")
        val posts = remoteDataSource.getPosts()
        // Log.d("PostRepositoryImpl", "Posts from remote: $posts")
        return posts.map { it.toDomain() }
    }

    override suspend fun fetchDetailedPost(postId: String): DetailedPost {
        val postDto = remoteDataSource.getPost(postId).toDomain()
        val comments = remoteDataSource.getComments(postId).map { it.toDomain() }
        return DetailedPost(
            post = postDto,
            comments = comments
        )
    }

    override suspend fun fetchReplies(commentId: String): List<Comment> {
        return remoteDataSource.getReplies(commentId).map { it.toDomain() }
    }

    override suspend fun createComment(postId: String, content: String) {
        val userId = remoteDataSource.getCurrentUserId() ?: throw Exception("User not authenticated")
        val commentCreateDto = CreateCommentDto(
            postId = postId,
            userId = userId,
            content = content,
        )
        remoteDataSource.createComment(commentCreateDto)
    }

    override suspend fun createReply(commentId: String, postId: String, content: String) {
        val userId = remoteDataSource.getCurrentUserId() ?: throw Exception("User not authenticated")
        val replyCreateDto = CreateCommentDto(
            parentId = commentId,
            userId = userId,
            content = content,
            postId = postId,
        )
        remoteDataSource.createReply(replyCreateDto)
    }

    override suspend fun likePost(postId: String) {
        val userId = remoteDataSource.getCurrentUserId() ?: throw Exception("User not authenticated")
        remoteDataSource.likePost(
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
}
