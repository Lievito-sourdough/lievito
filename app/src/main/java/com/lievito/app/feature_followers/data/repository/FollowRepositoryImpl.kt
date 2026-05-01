package com.lievito.app.feature_followers.data.repository

import com.lievito.app.feature_followers.data.network.source.FollowerRemoteDataSource
import com.lievito.app.feature_followers.domain.repository.FollowRepository
import com.lievito.app.feature_posts.data.mapper.toDomain
import com.lievito.app.feature_posts.domain.model.User

class FollowRepositoryImpl(
    private val remoteDataSource: FollowerRemoteDataSource
): FollowRepository {
    override suspend fun follow(user: User) {
        remoteDataSource.follow(user.userId)
    }

    override suspend fun unfollow(user: User) {
        remoteDataSource.unfollow(user.userId)
    }

    override suspend fun isFollowing(user: User): Boolean {
        return remoteDataSource.isFollowing(user.userId)
    }

    override suspend fun getFollowedIds(userIds: List<String>): List<String> {
        return remoteDataSource.getFollowedIds(userIds)
    }

    override suspend fun getFollowing(): List<User> {
        val dtos = remoteDataSource.getAllFollowing()
        return dtos.mapNotNull { it.followingUser?.toDomain() }
    }
}