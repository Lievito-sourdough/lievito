package com.lievito.app.feature_posts.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LikePostDto(
    @SerialName("post_id")
    val postId: String,
    @SerialName("user_id")
    val userId: String
)
