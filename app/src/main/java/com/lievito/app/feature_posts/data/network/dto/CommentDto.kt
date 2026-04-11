package com.lievito.app.feature_posts.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CommentDto(
    val id: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null,
    @SerialName("post_id")
    val postId: String? = null,
    @SerialName("user_id")
    val userId: String? = null,
    @SerialName("parent_comment_id")
    val parentId: String? = null,
    val content: String? = null,
    @SerialName("author")
    val author: UserDto? = null,
    @SerialName("replies_count")
    val replyCount: Long? = null,
    @SerialName("likes_count")
    val likesCount: Long? = null
)
