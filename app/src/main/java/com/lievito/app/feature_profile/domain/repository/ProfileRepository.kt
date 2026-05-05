package com.lievito.app.feature_profile.domain.repository

import com.lievito.app.feature_profile.domain.model.Profile

interface ProfileRepository {
    suspend fun searchUsers(query: String, limit: Long = 20, offset: Long = 0): List<Profile>
    suspend fun getUser(userId: String): Profile
    suspend fun updateBio(bio: String)
    suspend fun updateProfilePicture()
    suspend fun setPrivate(isPrivate: Boolean)
    suspend fun updateProfile(
        displayName: String,
        bio: String,
        isPrivate: Boolean,
        profilePictureUrl: String?,
        notificationPreference: com.lievito.app.feature_profile.domain.model.NotificationPreference
    )
    suspend fun deleteAccount()
}