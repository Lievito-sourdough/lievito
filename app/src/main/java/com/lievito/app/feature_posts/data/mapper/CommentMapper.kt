package com.lievito.app.feature_posts.data.mapper

import com.lievito.app.feature_posts.data.network.dto.CommentDto
import com.lievito.app.feature_posts.domain.model.Comment
import com.lievito.app.feature_posts.domain.model.User

fun CommentDto.toDomain(): Comment {
    return Comment(
        id = id ?: "",
        content = content ?: "",
        createdAt = createdAt ?: "",
        updatedAt = updatedAt ?: createdAt ?: "",
        author = author?.toDomain() ?: User(
            userId = userId ?: "",
            username = "Unknown",
            displayName = "Unknown User",
            profilePicture = ""
        ),
        repliesCount = replyCount?.toInt() ?: 0,
        likes = likesCount?.toInt() ?: 0,
        parentId = parentId,
        postId = postId ?: ""
    )
}
