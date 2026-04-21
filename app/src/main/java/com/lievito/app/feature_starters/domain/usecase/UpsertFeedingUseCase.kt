package com.lievito.app.feature_starters.domain.usecase

import com.lievito.app.feature_starters.data.local.dao.FeedingDao
import com.lievito.app.feature_starters.data.local.entity.toEntity
import com.lievito.app.feature_starters.domain.model.Feeding
import jakarta.inject.Inject

class UpsertFeedingUseCase @Inject constructor(
    private val feedingDao: FeedingDao
){
    suspend operator fun invoke(feeding: Feeding){
        feedingDao.upsertFeeding(feeding.toEntity())
    }
}