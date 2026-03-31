package com.lievito.app.feature_onboarding.domain.usecase

import android.util.Log
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * Forgetting passwrod usecase
 */
class ForgotPasswordUseCase @Inject constructor(
    private val supabaseClient: SupabaseClient
) {
    companion object {
        private const val TAG = "ForgotPasswordUseCase"
    }

    operator fun invoke(email: String): Flow<ForgotPasswordResult> = flow {
        emit(ForgotPasswordResult.Loading)
        try {
            Log.d(TAG, "Sending password reset email to: $email")
            supabaseClient.auth.resetPasswordForEmail(email)
            Log.d(TAG, "Password reset email sent successfully")
            emit(ForgotPasswordResult.Success)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send password reset email: ${e.message}", e)
            emit(ForgotPasswordResult.Error(e.message ?: "Failed to send reset email"))
        }
    }
}

sealed class ForgotPasswordResult {
    object Loading : ForgotPasswordResult()
    object Success : ForgotPasswordResult()
    data class Error(val message: String) : ForgotPasswordResult()
}
