package com.lievito.app.feature_posts.domain.model

data class Comment(
    val id: String,
    val content: String,
    val createdAt: String,
    val updatedAt: String,
    val author: User,
    val repliesCount: Int,
    val likes: Int,
    val parentId: String?,
    val postId: String,
    val isLikedByMe: Boolean = false,
)

data class CommentReplies(
    val comment: Comment,
    val replies: List<Comment>
)
