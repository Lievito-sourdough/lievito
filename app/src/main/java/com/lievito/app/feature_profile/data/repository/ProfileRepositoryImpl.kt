package com.lievito.app.feature_profile.data.repository

import com.lievito.app.feature_profile.data.mapper.toDomain
import com.lievito.app.feature_profile.data.network.source.ProfileRemoteDataSource
import com.lievito.app.feature_profile.domain.model.Profile
import com.lievito.app.feature_profile.domain.repository.ProfileRepository
import javax.inject.Inject

class ProfileRepositoryImpl @Inject constructor(
    private val remoteDataSource: ProfileRemoteDataSource
) : ProfileRepository {
    override suspend fun searchUsers(query: String, limit: Long, offset: Long): List<Profile> {
        return remoteDataSource.searchProfiles(query, limit, offset).map { it.toDomain() }
    }

    override suspend fun getUser(userId: String): Profile {
        return remoteDataSource.getProfile(userId).toDomain()
    }

    override suspend fun updateBio(bio: String) {
        val userId = remoteDataSource.getCurrentUserId() ?: return
        remoteDataSource.updateProfileDetails(userId, bio, null)
    }

    override suspend fun updateProfilePicture() {
        // TODO: Implement image upload if needed outside of updateProfile
    }

    override suspend fun setPrivate(isPrivate: Boolean) {
        val userId = remoteDataSource.getCurrentUserId() ?: return
        remoteDataSource.updateProfileDetails(userId, null, isPrivate)
    }

    override suspend fun updateProfile(
        displayName: String,
        bio: String,
        isPrivate: Boolean,
        profilePictureUrl: String?,
        notificationPreference: com.lievito.app.feature_profile.domain.model.NotificationPreference
    ) {
        val userId = remoteDataSource.getCurrentUserId() ?: return
        remoteDataSource.updateProfileMain(userId, displayName, profilePictureUrl)
        remoteDataSource.updateProfileDetails(userId, bio, isPrivate, notificationPreference.name)
    }

    override suspend fun deleteAccount() {
        remoteDataSource.deleteAccount()
    }
}
