package com.lievito.app.feature_posts.domain.repository

import com.lievito.app.feature_posts.data.network.dto.CommentDto
import com.lievito.app.feature_posts.domain.model.Comment
import com.lievito.app.feature_posts.domain.model.DetailedPost
import com.lievito.app.feature_posts.domain.model.Post

interface PostRepository {
    suspend fun fetchPosts(): List<Post>

    suspend fun fetchDetailedPost(postId: String): DetailedPost

    suspend fun fetchReplies(commentId: String): List<Comment>

    suspend fun createComment(postId: String, content: String)

    suspend fun createReply(commentId: String, postId: String, content: String)

    suspend fun likePost(postId: String, userId: String)

    suspend fun likeComment(commentId: String, userId: String)
}
