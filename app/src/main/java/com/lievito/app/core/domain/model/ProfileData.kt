package com.lievito.app.core.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileData(
    val user_id: String,
    val username: String,
    val display_name: String,
    @SerialName("profile_picture")
    val profile_picture: String? = null
)

sealed class UploadImageResult {
    data object Loading : UploadImageResult()
    data class Success(val url: String) : UploadImageResult()
    data class Error(val message: String) : UploadImageResult()
}
