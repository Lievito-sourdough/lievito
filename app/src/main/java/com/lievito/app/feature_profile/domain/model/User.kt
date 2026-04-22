package com.lievito.app.feature_profile.domain.model

data class User(
    val id: String,
    val username: String,
    val displayName: String,
    val profilePicture: String,
    val followers: Double,
    val recipes: Double,
    val posts: Double,
    val isPrivate: Boolean = false
)