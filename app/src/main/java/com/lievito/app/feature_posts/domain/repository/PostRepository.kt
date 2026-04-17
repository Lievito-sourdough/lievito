package com.lievito.app.feature_posts.domain.repository

import com.lievito.app.feature_posts.data.network.dto.CommentDto
import com.lievito.app.feature_posts.domain.model.Comment
import com.lievito.app.feature_posts.domain.model.DetailedPost
import com.lievito.app.feature_posts.domain.model.Post

interface PostRepository {
    suspend fun fetchPosts(): List<Post>

    suspend fun fetchDetailedPost(postId: String): DetailedPost

    suspend fun upsertPost(post: Post)

    suspend fun deletePost(postId: String)

    suspend fun getCurrentUserId(): String?

    suspend fun fetchReplies(commentId: String): List<Comment>

    suspend fun upsertComment(postId: String, content: String)

    suspend fun upsertReply(commentId: String, postId: String, content: String)
    suspend fun likePost(postId: String)

    suspend fun unlikePost(postId: String)

    suspend fun likeComment(commentId: String)

    suspend fun unlikeComment(commentId: String)
}
