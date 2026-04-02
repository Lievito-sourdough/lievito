package com.lievito.app.feature_onboarding.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GetUserEmailParams(
    @SerialName("user_uuid")
    val userUuid: String
)

@Serializable
data class GetUserEmailResponse(
    val email: String
)