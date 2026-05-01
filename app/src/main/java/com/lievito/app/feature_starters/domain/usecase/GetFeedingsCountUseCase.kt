package com.lievito.app.feature_starters.domain.usecase

import com.lievito.app.feature_starters.data.local.dao.FeedingDao
import com.lievito.app.feature_starters.data.local.entity.FeedingEntity
import com.lievito.app.feature_starters.data.local.entity.toDomain
import com.lievito.app.feature_starters.domain.model.Feeding
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetFeedingsCountUseCase @Inject constructor(
    private val feedingDao: FeedingDao
){
    operator fun invoke(starterId:String):Flow<List<Feeding>>{
        return feedingDao.getFeedingsForStarter(starterId)
            .map {entities -> entities.map {it.toDomain()} }
    }
}