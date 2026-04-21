package com.lievito.app.feature_starters.domain.usecase

import com.lievito.app.core.presentation.navigation.Screen
import com.lievito.app.feature_starters.data.local.dao.StarterDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class DeleteStarterUseCase @Inject constructor(
    private val starterDao: StarterDao
){
    suspend operator fun invoke(id: String){
        starterDao.deleteStarterByKey(id)
    }
}