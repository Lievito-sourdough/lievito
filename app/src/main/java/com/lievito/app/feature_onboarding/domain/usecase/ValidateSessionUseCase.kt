package com.lievito.app.feature_onboarding.domain.usecase

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import javax.inject.Inject

/**
 * Use case for validating a user's session.
 *
 * @param supabaseClient The Supabase client instance, injected by hilt
 */
class ValidateSessionUseCase @Inject constructor(
    private val supabaseClient: SupabaseClient
) {
    suspend fun validate(): SessionValidationResult {
        val currentSession =
            supabaseClient.auth.currentSessionOrNull() ?: return SessionValidationResult.Invalid

        // NOTE: If we cant retreive the user, log them out
        return try {
            supabaseClient.auth.retrieveUser(currentSession.accessToken)
            SessionValidationResult.Valid
        } catch (_: Exception) {
            SessionValidationResult.Invalid
        }
    }
}

sealed class SessionValidationResult {
    object Valid : SessionValidationResult()
    object Invalid : SessionValidationResult()
}