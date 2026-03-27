package com.lievito.app.feature_onboarding.domain.usecase

import com.lievito.app.feature_onboarding.domain.model.Session
import com.lievito.app.feature_onboarding.domain.model.AuthResult
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * Use case for logging in a user.
 *
 * @param supabaseClient The Supabase client instance, injected by hilt
 */
class LoginUseCase @Inject constructor(
    private val supabaseClient: SupabaseClient
) {
    operator fun invoke(email: String, password: String): Flow<AuthResult<Session>> = flow {
        emit(AuthResult.Loading)
        try {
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
                emit(AuthResult.Error("Login failed - no session"))
            }
        } catch (e: Exception) {
            emit(AuthResult.Error(e.message ?: "Login failed"))
        }
    }
}