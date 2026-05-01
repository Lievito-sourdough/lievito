package com.lievito.app.feature_followers.data.network.dto

import com.lievito.app.feature_posts.data.network.dto.UserDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FollowDto(
    @SerialName("created_at")
    val createdAt: String? = null,
    val follower: String? = null,
    val following: String? = null,
    @SerialName("following_user")
    val followingUser: UserDto? = null
)
