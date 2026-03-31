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

class LoginUseCase @Inject constructor(
    private val supabaseClient: SupabaseClient
) {
    companion object {
        private const val TAG = "LoginUseCase"
    }

    operator fun invoke(emailOrUsername: String, password: String): Flow<AuthResult<Session>> = flow {
        emit(AuthResult.Loading)
        try {
            val email = if (emailOrUsername.contains("@")) {
                emailOrUsername
            } else {
                Log.d(TAG, "Looks like username, looking up email for: $emailOrUsername")
                try {
                    val profiles = supabaseClient.postgrest["profiles"]
                        .select()
                        .decodeList<ProfileLookup>()
                    val profile = profiles.find { 
                        it.username.lowercase() == emailOrUsername.lowercase() 
                    }
                    if (profile != null && profile.email.isNotEmpty()) {
                        profile.email
                    } else {
                        emailOrUsername
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to lookup username: ${e.message}")
                    emailOrUsername
                }
            }

            Log.d(TAG, "Logging in with email: $email")
            supabaseClient.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            val session = supabaseClient.auth.currentSessionOrNull()
            if (session != null) {
                emit(
                    AuthResult.Success(
                        Session(
                            accessToken = session.accessToken,
                            refreshToken = session.refreshToken,
                            userId = session.user?.id ?: ""
                        )
                    )
                )
            } else {
                Log.w(TAG, "Login succeeded but no session returned")
                emit(AuthResult.Error("Invalid credentials"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Login failed: ${e.message}", e)
            val errorMsg = e.message ?: "Login failed"
            val isAuthError = errorMsg.contains("invalid", ignoreCase = true) ||
                              errorMsg.contains("Invalid", ignoreCase = true) ||
                              errorMsg.contains("credentials", ignoreCase = true) ||
                              errorMsg.contains("Credentials", ignoreCase = true) ||
                              errorMsg.contains("email", ignoreCase = true) ||
                              errorMsg.contains("password", ignoreCase = true)
            val userMessage = if (isAuthError) "Invalid credentials" else errorMsg
            emit(AuthResult.Error(userMessage))
        }
    }
}

@kotlinx.serialization.Serializable
private data class ProfileLookup(
    val user_id: String,
    val username: String,
    val email: String
)
