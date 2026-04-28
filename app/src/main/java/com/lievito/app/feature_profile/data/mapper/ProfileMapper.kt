package com.lievito.app.feature_profile.data.mapper

import com.lievito.app.feature_profile.data.network.dto.DetailedProfileDto
import com.lievito.app.feature_profile.data.network.dto.UpdateProfileDto
import com.lievito.app.feature_profile.domain.model.Profile

fun DetailedProfileDto.toDomain(): Profile {
    return Profile(
        id = this.userId,
        username = this.username,
        displayName = this.displayName,
        profilePicture = this.profilePicture ?: "",
        followers = this.details?.followers ?: 0,
        following = this.details?.following ?: 0,
        recipes = this.details?.recipes ?: 0,
        posts = this.details?.posts ?: 0,
        bio = this.details?.bio ?: "",
        isPrivate = this.details?.isPrivate ?: false
    )
}

fun Profile.toUpdateDto(): UpdateProfileDto {
    return UpdateProfileDto(
        userId = this.id,
        bio = this.bio,
        isPrivateProfile = this.isPrivate
    )
}
