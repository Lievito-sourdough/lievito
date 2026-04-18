package com.lievito.app.feature_posts.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateCommentDto(
    val id: String? = null,
    @SerialName("post_id")
    val postId: String,
    @SerialName("user_id")
    val userId: String,
    @SerialName("parent_comment_id")
    val parentId: String? = null,
    val content: String,
)
