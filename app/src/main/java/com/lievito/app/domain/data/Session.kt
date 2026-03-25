package com.lievito.app.domain.data

/**
 * User session
 */
data class Session(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val expiresAt: Long? = null
)
