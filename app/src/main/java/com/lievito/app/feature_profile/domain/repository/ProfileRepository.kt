package com.lievito.app.feature_profile.domain.repository

import com.lievito.app.feature_profile.domain.model.Profile

interface ProfileRepository {
    suspend fun searchUsers(query: String): List<Profile>
    suspend fun getUser(userId: String): Profile
    suspend fun updateBio(bio: String)
    suspend fun updateProfilePicture()
    suspend fun setPrivate(isPrivate: Boolean)
}