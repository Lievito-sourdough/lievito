package com.lievito.app.feature_followers.domain.model

import com.lievito.app.feature_posts.domain.model.User

data class Follow(
    val follower: User,
    val following: User
)
