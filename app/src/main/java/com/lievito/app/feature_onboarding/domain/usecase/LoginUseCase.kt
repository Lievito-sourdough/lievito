package com.lievito.app.feature_onboarding.domain.usecase

import android.util.Log
import com.lievito.app.feature_onboarding.domain.model.AuthResult
import com.lievito.app.feature_onboarding.domain.model.GetUserEmailParams
import com.lievito.app.feature_onboarding.domain.model.GetUserEmailResponse
import com.lievito.app.feature_onboarding.domain.model.ProfileLookup
import com.lievito.app.feature_onboarding.domain.model.Session
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val supabaseClient: SupabaseClient
) {
    companion object {
        private const val TAG = "LoginUseCase"
    }

    operator fun invoke(emailOrUsername: String, password: String): Flow<AuthResult<Session>> =
        flow {
            emit(AuthResult.Loading)

            val email = if (emailOrUsername.contains("@")) {
                emailOrUsername
            } else {
                val emailOrNull = lookupEmailByUsername(emailOrUsername)
                if (emailOrNull == null) {
                    emit(AuthResult.Error("User not found"))
                    return@flow
                }
                emailOrNull
            }

            signInWithEmail(email, password).collect { emit(it) }
        }

    private suspend fun lookupEmailByUsername(username: String): String? {
        Log.d(TAG, "Looking up email for username: $username")

        val profiles = supabaseClient.postgrest["profiles"]
            .select()
            .decodeList<ProfileLookup>()

        val profile = profiles.find { it.username.equals(username, ignoreCase = true) }
            ?: run {
                Log.d(TAG, "No profile found for username: $username")
                return null
            }

        Log.d(TAG, "Found profile with userId: ${profile.userId}")

        val result = supabaseClient.postgrest.rpc(
            "get_user_email",
            GetUserEmailParams(userUuid = profile.userId)
        )
        val email = result.decodeAs<GetUserEmailResponse>().email

        if (email.isEmpty()) {
            Log.d(TAG, "Email not found for user")
            return null
        }

        Log.d(TAG, "Retrieved email: $email")
        return email
    }

    private fun signInWithEmail(
        email: String,
        password: String
    ): Flow<AuthResult<Session>> =
        flow {
            try {
                Log.d(TAG, "Signing in with email: $email")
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
                emit(parseAuthError(e))
            }
        }

    private fun parseAuthError(e: Exception): AuthResult.Error {
        val errorMsg = e.message ?: "Login failed"
        val isAuthError = errorMsg.contains("invalid", ignoreCase = true) ||
                errorMsg.contains("credentials", ignoreCase = true) ||
                errorMsg.contains("email", ignoreCase = true) ||
                errorMsg.contains("password", ignoreCase = true)
        val userMessage = if (isAuthError) "Invalid credentials" else errorMsg
        return AuthResult.Error(userMessage)
    }
}