package com.lievito.app.feature_posts.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreatePostDto(
    val id: String? = null,
    val title: String,
    val content: String,
    @SerialName("user_id")
    val userId: String,
    val media: List<String>? = null,
)
