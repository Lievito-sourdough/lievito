package com.lievito.app.core.domain.model

/**
 * A sealed class representing state of an asynchronous operation
 *
 * Wraps data that loads asynchronously, and provides state for loading, success, and errors
 *  ## Example Usage
 * ```kotlin
 * // Repository returns Flow<Resource<Session>>
 * repository.login(email, password).collect { resource ->
 *  when (resource) {
 *      is Resource.Loading -> viewModel.setLoading(true)
 *      is Resource.Success -> viewModel.onLoginSuccess(resource.data)
 *      is Resource.Error -> viewModel.showError(resource.message)
 *  }
 * }
 * ```
 */
open class Resource<out T> {
    /** Operation is in progress */
    object Loading : Resource<Nothing>()

    /** Operation completed succesfully with data */
    data class Success<T>(val data: T) : Resource<T>()

    /** Operation failed with an error message */
    data class Error(val message: String) : Resource<Nothing>()
}
