package com.lievito.app.feature_followers.domain.repository

import com.lievito.app.feature_posts.domain.model.User

interface FollowRepository {
    suspend fun follow(user: User)
    suspend fun unfollow(user: User)
    suspend fun isFollowing(user: User): Boolean
    suspend fun getFollowing(): List<User>
}