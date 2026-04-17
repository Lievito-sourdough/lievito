package com.lievito.app.feature_posts.domain.model

data class Post(
    val id: String,
    val title: String,
    val content: String,
    val createdAt: String,
    val updatedAt: String,
    val author: User,
    val commentsCount: Int,
    val likesCount: Int,
    val images: List<String>,
    val isLikedByMe: Boolean = false,
)

data class DetailedPost(
    val post: Post,
    val comments: List<Comment>
)