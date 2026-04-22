package com.lievito.app.feature_followers.data.mapper

import com.lievito.app.feature_followers.data.network.dto.CreateFollowDto
import com.lievito.app.feature_followers.data.network.dto.FollowDto
import com.lievito.app.feature_followers.domain.model.Follow
import com.lievito.app.feature_posts.domain.model.User

fun FollowDto.toDomain(): Follow {
    return Follow(
        follower = User(
            userId = following?:"",
            username = "",
            profilePicture = "",
            displayName = "",
        ),
        following = User(
            userId = following?:"",
            username = "",
            profilePicture = "",
            displayName = "",
        )
    )
}

fun Follow.toCreateDto(): CreateFollowDto {
    return CreateFollowDto (
        follower = follower.userId,
        following = following.userId,
    )
}