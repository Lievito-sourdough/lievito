package com.lievito.app.feature_onboarding.domain.usecase

import android.util.Log
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * Reset password usecase
 */
class ResetPasswordUseCase @Inject constructor(
    private val supabaseClient: SupabaseClient
) {
    companion object {
        private const val TAG = "ResetPasswordUseCase"
    }

    operator fun invoke(newPassword: String): Flow<ResetPasswordResult> = flow {
        emit(ResetPasswordResult.Loading)
        try {
            val currentSession = supabaseClient.auth.currentSessionOrNull()
            if (currentSession == null) {
                Log.w(TAG, "No session found - user needs to log in first")
                emit(ResetPasswordResult.Error("Session expired. Please request a new password reset link."))
                return@flow
            }

            Log.d(TAG, "Updating password for user: ${currentSession.user?.id}")
            supabaseClient.auth.updateUser {
                this.password = newPassword
            }
            Log.d(TAG, "Password updated successfully")

            emit(ResetPasswordResult.Success)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to reset password: ${e.message}", e)
            emit(ResetPasswordResult.Error(e.message ?: "Failed to reset password"))
        }
    }
}

sealed class ResetPasswordResult {
    object Loading : ResetPasswordResult()
    object Success : ResetPasswordResult()
    data class Error(val message: String) : ResetPasswordResult()
}
