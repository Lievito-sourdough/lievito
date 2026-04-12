package com.lievito.app.feature_posts.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LikeCommentDto(
    @SerialName("comment_id")
    val commentId: String,
    @SerialName("user_id")
    val userId: String
)
