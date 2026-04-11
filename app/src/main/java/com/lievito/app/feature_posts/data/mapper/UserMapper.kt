package com.lievito.app.feature_posts.data.mapper

import com.lievito.app.feature_posts.data.network.dto.UserDto
import com.lievito.app.feature_posts.domain.model.User

fun UserDto.toDomain(): User {
    return User(
        userId = userId ?: "",
        username = username ?: "Unknown",
        displayName = displayName ?: "Unknown User",
        profilePicture = profilePicture ?: "",
    )
}

fun User.toDto(): UserDto {
    return UserDto(
        userId = userId,
        username = username,
        displayName = displayName,
        profilePicture = profilePicture
    )
}
