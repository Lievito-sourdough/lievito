package com.lievito.app.core.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileData(
    @SerialName("user_id")
    val userId: String,
    @SerialName("username")
    val username: String,
    @SerialName("display_name")
    val displayName: String,
    @SerialName("profile_picture")
    val profilePicture: String? = null
)

sealed class UploadImageResult {
    data object Loading : UploadImageResult()
    data class Success(val url: String) : UploadImageResult()
    data class Error(val message: String) : UploadImageResult()
}
