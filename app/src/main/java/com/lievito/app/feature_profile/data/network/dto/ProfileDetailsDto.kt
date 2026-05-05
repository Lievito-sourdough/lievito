package com.lievito.app.feature_profile.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileDetailsDto(
    @SerialName("user_id")
    val userId: String,
    val bio: String? = "",
    val followers: Int = 0,
    val following: Int = 0,
    val recipes: Int = 0,
    val posts: Int = 0,
    @SerialName("private_profile")
    val isPrivate: Boolean = false,
    @SerialName("notification_preference")
    val notificationPreference: String = "ALL"
)
