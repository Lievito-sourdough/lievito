package com.lievito.app.feature_onboarding.domain.usecase

import android.util.Log
import com.lievito.app.feature_onboarding.domain.model.Session
import com.lievito.app.feature_onboarding.domain.model.AuthResult
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class SignupUseCase @Inject constructor(
    private val supabaseClient: SupabaseClient
) {
    companion object {
        private const val TAG = "SignupUseCase"
    }

    operator fun invoke(
        email: String,
        password: String
    ): Flow<AuthResult<Session>> = flow {
        emit(AuthResult.Loading)
        try {
            Log.d(TAG, "Signing up user: $email")
            supabaseClient.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }
            val session = supabaseClient.auth.currentSessionOrNull()
            if (session != null) {
                val userId = session.user?.id
                Log.d(TAG, "Signup successful, userId: $userId")
                
                // Create profile with email for username lookup
                if (userId != null) {
                    try {
                        supabaseClient.postgrest["profiles"].insert(
                            mapOf(
                                "user_id" to userId,
                                "email" to email,
                                "username" to "",
                                "display_name" to ""
                            )
                        )
                        Log.d(TAG, "Profile created with email for lookup")
                    } catch (profileError: Exception) {
                        Log.w(TAG, "Failed to create profile: ${profileError.message}")
                    }
                }
                
                emit(
                    AuthResult.Success(
                        Session(
                            accessToken = session.accessToken,
                            refreshToken = session.refreshToken,
                            userId = userId ?: ""
                        )
                    )
                )
            } else {
                Log.d(TAG, "Signup pending email confirmation")
                emit(AuthResult.EmailConfirmationPending)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Signup failed: ${e.message}", e)
            emit(AuthResult.Error(e.message ?: "Signup failed"))
        }
    }
}
