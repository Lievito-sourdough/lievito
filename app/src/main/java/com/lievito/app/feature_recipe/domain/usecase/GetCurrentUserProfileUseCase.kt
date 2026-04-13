package com.lievito.app.feature_recipe.domain.usecase

import android.util.Log
import com.lievito.app.core.domain.model.ProfileData
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_recipe.domain.model.UserRef
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class GetCurrentUserProfileUseCase @Inject constructor(
    private val supabaseClient: SupabaseClient
) {
    companion object {
        private const val TAG = "GetCurrentUserProfile"
    }

    operator fun invoke(): Flow<Resource<UserRef?>> = flow {
        emit(Resource.Loading)
        try {
            val session = supabaseClient.auth.currentSessionOrNull()
            if (session == null || session.user == null) {
                Log.d(TAG, "No session found")
                emit(Resource.Success(null))
                return@flow
            }

            val userId = session.user?.id
            Log.d(TAG, "Fetching profile for user: $userId")

            val profile = supabaseClient.postgrest["profiles"]
                .select()
                .decodeList<ProfileData>()
                .find { it.user_id == userId }

            if (profile != null) {
                val userRef = UserRef(
                    userId = profile.user_id,
                    username = profile.username,
                    displayName = profile.display_name,
                    avatarUrl = profile.profile_picture
                )
                Log.d(TAG, "Profile found: ${userRef.displayName}")
                Log.d(TAG, "Avatar URL: ${profile.profile_picture}")
                emit(Resource.Success(userRef))
            } else {
                Log.d(TAG, "Profile not found")
                emit(Resource.Success(null))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get profile: ${e.message}", e)
            emit(Resource.Error(e.message ?: "Failed to get profile"))
        }
    }
}
