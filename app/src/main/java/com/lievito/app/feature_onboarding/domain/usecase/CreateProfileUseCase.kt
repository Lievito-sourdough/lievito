package com.lievito.app.feature_onboarding.domain.usecase

import android.util.Log
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * Create profile usecase
 */
class CreateProfileUseCase @Inject constructor(
    private val supabaseClient: SupabaseClient
) {
    companion object {
        private const val TAG = "CreateProfileUseCase"
    }

    operator fun invoke(
        userId: String,
        username: String,
        displayName: String,
        profilePictureUrl: String? = null
    ): Flow<CreateProfileResult> = flow {
        emit(CreateProfileResult.Loading)
        try {
            Log.d(
                TAG,
                "Creating profile for userId: $userId, username: $username, displayName: $displayName, profilePictureUrl: $profilePictureUrl"
            )

            val profileMap = mutableMapOf(
                "user_id" to userId,
                "username" to username.lowercase(),
                "display_name" to displayName
            )

            profilePictureUrl?.let {
                profileMap["profile_picture"] = it
            }

            // Insert into profiles
            supabaseClient.from("profiles").insert(profileMap)
            
            // Also initialize profile_details with defaults
            val detailsMap = mapOf(
                "user_id" to userId,
                "bio" to "",
                "followers" to 0,
                "following" to 0,
                "recipes" to 0,
                "posts" to 0,
                "private_profile" to false
            )
            supabaseClient.from("profile_details").insert(detailsMap)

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
