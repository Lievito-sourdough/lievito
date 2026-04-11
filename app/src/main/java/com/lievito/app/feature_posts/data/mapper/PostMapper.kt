package com.lievito.app.feature_posts.data.mapper

import com.lievito.app.feature_posts.data.network.dto.PostDto
import com.lievito.app.feature_posts.domain.model.Post
import com.lievito.app.feature_posts.domain.model.User

fun PostDto.toDomain(): Post {
    return Post(
        id = id ?: "",
        title = title ?: "",
        content = content ?: "",
        createdAt = createdAt ?: "",
        updatedAt = updatedAt ?: createdAt ?: "",
        likesCount = likesCount?.toInt() ?: 0,
        images = media ?: emptyList(),
        author = author?.toDomain() ?: User(
            userId = userId ?: "",
            username = "Unknown",
            displayName = "Unknown User",
            profilePicture = ""
        ),
        commentsCount = commentCount?.toInt() ?: 0
    )
}
