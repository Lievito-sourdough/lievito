package com.lievito.app.feature_profile.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UpdateProfileDto(
    @SerialName("user_id")
    val userId: String? = null,
    val bio: String? = null,
    @SerialName("private_profile")
    val isPrivateProfile: Boolean? = null
)