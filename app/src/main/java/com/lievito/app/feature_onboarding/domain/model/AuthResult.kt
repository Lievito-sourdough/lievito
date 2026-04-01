package com.lievito.app.feature_onboarding.domain.model

import com.lievito.app.core.domain.model.Resource

/**
 * Represents the result of an authentication operation.
 * Extendss the resource with a EmailConfirmation pending state, which is useful for UI updates
 *
 * @param T The type of data associated with the authentication result.
 */
sealed class AuthResult<out T> : Resource<T>() {
    object Loading : AuthResult<Nothing>()

    data class Success<T>(val data: T) : AuthResult<T>()

    data class Error(val message: String) : AuthResult<Nothing>()

    object EmailConfirmationPending : AuthResult<Nothing>()
}