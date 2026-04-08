package com.lievito.app.feature_recipe.domain.model

/**
 * Data class for a user reference.
 * @param userId unique identifier for the user
 * @param username username of the user
 * @param displayName display name of the user
 * @param avatarUrl url to the user's avatar
 */
data class UserRef(
    val userId: String,
    val username: String,
    val displayName: String,
    val avatarUrl: String?
)
