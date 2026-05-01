package com.lievito.app.feature_starters.domain.usecase

import com.lievito.app.feature_starters.data.local.dao.StarterDao
import com.lievito.app.feature_starters.data.local.entity.StarterEntity
import io.github.jan.supabase.SupabaseClient
import jakarta.inject.Inject



class UpsertStarterUseCase @Inject constructor(
    private val starterDao: StarterDao
){
    suspend operator fun invoke(starter: StarterEntity){
        starterDao.upsertStarter(starter)
    }

}







sealed class CreateStarterUseCaseResult{
    object Loading : CreateStarterUseCaseResult()
    object Success : CreateStarterUseCaseResult()
    data class Error(val message: String) : CreateStarterUseCaseResult()
}