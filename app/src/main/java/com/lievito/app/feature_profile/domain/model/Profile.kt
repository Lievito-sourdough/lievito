package com.lievito.app.feature_profile.domain.model

data class Profile(
    val id: String,
    val username: String,
    val displayName: String,
    val profilePicture: String,
    val followers: Int,
    val following: Int = 0,
    val recipes: Int,
    val posts: Int,
    val bio: String = "",
    val isPrivate: Boolean = false,
    val isFollowing: Boolean = false,
    val notificationPreference: NotificationPreference = NotificationPreference.ALL
)

enum class NotificationPreference {
    ALL, FOLLOWER, NONE
}
