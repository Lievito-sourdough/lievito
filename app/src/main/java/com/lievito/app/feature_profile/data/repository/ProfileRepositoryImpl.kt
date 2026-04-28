package com.lievito.app.feature_profile.data.repository

import com.lievito.app.feature_profile.data.mapper.toDomain
import com.lievito.app.feature_profile.data.network.dto.UpdateProfileDto
import com.lievito.app.feature_profile.data.network.source.ProfileRemoteDataSource
import com.lievito.app.feature_profile.domain.model.Profile
import com.lievito.app.feature_profile.domain.repository.ProfileRepository
import javax.inject.Inject

class ProfileRepositoryImpl @Inject constructor(
    private val remoteDataSource: ProfileRemoteDataSource
) : ProfileRepository {
    override suspend fun searchUsers(query: String): List<Profile> {
        return remoteDataSource.searchProfiles(query).map { it.toDomain() }
    }

    override suspend fun getUser(userId: String): Profile {
        return remoteDataSource.getProfile(userId).toDomain()
    }

    override suspend fun updateBio(bio: String) {
        val userId = remoteDataSource.getCurrentUserId() ?: return
        remoteDataSource.updateProfile(UpdateProfileDto(userId, bio, false))
    }

    override suspend fun updateProfilePicture() {
        // TODO: Implement image upload
    }

    override suspend fun setPrivate(isPrivate: Boolean) {
        val userId = remoteDataSource.getCurrentUserId() ?: return
        remoteDataSource.updateProfile(UpdateProfileDto(userId, "", isPrivate))
    }
}
