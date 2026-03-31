package com.lievito.app.feature_onboarding.domain.usecase

import android.util.Log
import com.lievito.app.feature_onboarding.domain.model.Profile
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * Check if a username is available
 */
class CheckUsernameUseCase @Inject constructor(
    private val supabaseClient: SupabaseClient
) {
    companion object {
        private const val TAG = "CheckUsernameUseCase"
    }

    operator fun invoke(username: String): Flow<UsernameCheckResult> = flow {
        emit(UsernameCheckResult.Loading)
        try {
            Log.d(TAG, "Checking username: $username")
            val response = supabaseClient.postgrest["profiles"]
                .select()
            val existingUsers = response.decodeList<Profile>()
            Log.d(TAG, "Found ${existingUsers.size} profiles")

            val isTaken = existingUsers.any {
                it.username.lowercase() == username.lowercase()
            }
            Log.d(TAG, "Username '$username' is taken: $isTaken")

            emit(
                if (isTaken) UsernameCheckResult.Taken
                else UsernameCheckResult.Available
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error checking username: ${e.message}", e)
            emit(UsernameCheckResult.Error(e.message ?: "Failed to check username"))
        }
    }
}

sealed class UsernameCheckResult {
    object Loading : UsernameCheckResult()
    object Available : UsernameCheckResult()
    object Taken : UsernameCheckResult()
    data class Error(val message: String) : UsernameCheckResult()
}
