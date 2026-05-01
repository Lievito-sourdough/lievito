package com.lievito.app.feature_profile.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DetailedProfileDto(
    @SerialName("user_id")
    val userId: String,
    val username: String,
    @SerialName("display_name")
    val displayName: String,
    @SerialName("profile_picture")
    val profilePicture: String? = null,

    // Representing join
    @SerialName("profile_details")
    val details: ProfileDetailsDto? = null
)
