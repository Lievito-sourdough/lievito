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
 * Use case for logging out a user.
 *
 * @param supabaseClient The Supabase client instance, injected by hilt
 */
class LogoutUseCase @Inject constructor(
    private val supabaseClient: SupabaseClient
) {
    operator fun invoke(): Flow<AuthResult<Session>> = flow {
        emit(AuthResult.Loading)
        try {
            supabaseClient.auth.signOut()
        } catch (e: Exception) {
            emit(AuthResult.Error(e.message ?: "Failed to signout"))
        }
    }
}