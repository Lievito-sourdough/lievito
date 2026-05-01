package com.lievito.app.feature_profile.domain.usecase

import com.lievito.app.feature_profile.domain.repository.ProfileRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth

class DeleteAccountUseCase(
    private val repository: ProfileRepository,
    private val supabaseClient: SupabaseClient
) {
    suspend operator fun invoke() {
        repository.deleteAccount()
        supabaseClient.auth.signOut()
    }
}
