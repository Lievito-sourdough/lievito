package com.lievito.app.feature_onboarding.domain.model

/**
 * User session
 */
data class Session(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val expiresAt: Long? = null
)