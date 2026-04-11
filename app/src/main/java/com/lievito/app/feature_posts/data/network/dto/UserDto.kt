package com.lievito.app.feature_posts.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    @SerialName("user_id")
    val userId: String? = null,
    val username: String? = null,
    @SerialName("display_name")
    val displayName: String? = null,
    @SerialName("profile_picture")
    val profilePicture: String? = null,
)
