package com.lievito.app.feature_onboarding.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Profile(
    @SerialName("user_id")
    val userId: String,
    val username: String,
    @SerialName("display_name")
    val displayName: String
)

@Serializable
data class ProfileLookup(
    @SerialName("user_id")
    val userId: String,
    val username: String
)
