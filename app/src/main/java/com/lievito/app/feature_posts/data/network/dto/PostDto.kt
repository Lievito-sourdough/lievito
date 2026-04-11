package com.lievito.app.feature_posts.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PostDto(
    val id: String? = null,
    val title: String? = null,
    val content: String? = null,
    @SerialName("user_id")
    val userId: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null,
    val media: List<String>? = null,
    @SerialName("author")
    val author: UserDto? = null,
    @SerialName("comments_count")
    val commentCount: Long? = null,
    @SerialName("likes_count")
    val likesCount: Long? = null
)
