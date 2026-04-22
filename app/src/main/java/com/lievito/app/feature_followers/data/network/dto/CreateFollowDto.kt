package com.lievito.app.feature_followers.data.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateFollowDto(
    val follower: String,
    val following: String,
)
