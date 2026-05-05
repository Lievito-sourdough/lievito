package com.lievito.app.feature_onboarding.domain.usecase

import android.util.Log
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.Serializable

@Serializable
private data class ProfileInsertDto(
    val user_id: String,
    val username: String,
    val display_name: String,
    val profile_picture: String? = null
)

@Serializable
private data class ProfileDetailsInsertDto(
    val user_id: String,
    val bio: String = "",
    val followers: Int = 0,
    val following: Int = 0,
    val recipes: Int = 0,
    val posts: Int = 0,
    val private_profile: Boolean = false,
    val notification_preference: String = "ALL"
)

/**
 * Create profile usecase
 */
class CreateProfileUseCase(
    private val supabaseClient: SupabaseClient
) {
    companion object {
        private const val TAG = "CreateProfileUseCase"
    }

    operator fun invoke(
        userId: String,
        username: String,
        displayName: String,
        profilePictureUrl: String? = null,
        isPrivate: Boolean = false,
        notificationPreference: String = "ALL"
    ): Flow<CreateProfileResult> = flow {
        emit(CreateProfileResult.Loading)
        try {
            Log.d(
                TAG,
                "Creating profile for userId: $userId, username: $username, displayName: $displayName"
            )

            val profileDto = ProfileInsertDto(
                user_id = userId,
                username = username.lowercase(),
                display_name = displayName,
                profile_picture = profilePictureUrl
            )
            supabaseClient.from("profiles").insert(profileDto)

            val detailsDto = ProfileDetailsInsertDto(
                user_id = userId,
                private_profile = isPrivate,
                notification_preference = notificationPreference
            )
            supabaseClient.from("profile_details").insert(detailsDto)

            Log.d(TAG, "Profile and details created successfully!")

            emit(CreateProfileResult.Success)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create profile: ${e.message}", e)
            emit(CreateProfileResult.Error(e.message ?: "Failed to create profile"))
        }
    }
}

sealed class CreateProfileResult {
    object Loading : CreateProfileResult()
    object Success : CreateProfileResult()
    data class Error(val message: String) : CreateProfileResult()
}
