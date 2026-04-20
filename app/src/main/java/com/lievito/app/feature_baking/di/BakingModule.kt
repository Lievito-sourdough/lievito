package com.lievito.app.feature_baking.di

import android.content.Context
import androidx.room.Room
import com.lievito.app.feature_baking.data.local.dao.BakingDao
import com.lievito.app.feature_baking.data.local.db.BakingDatabase
import com.lievito.app.feature_baking.data.repository.BakingRepositoryImpl
import com.lievito.app.feature_baking.domain.repository.BakingRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Dagger module for the baking feature.
 */
@Module
@InstallIn(SingletonComponent::class)
object BakingModule {
    @Provides
    @Singleton
    fun provideBakingDatabase(
        @ApplicationContext context: Context
    ): BakingDatabase {
        return Room.databaseBuilder(
            context,
            BakingDatabase::class.java,
            "baking_database"
        ).fallbackToDestructiveMigration(false).build()
    }

    @Provides
    fun provideBakingDao(
        db: BakingDatabase
    ) = db.bakingDao(
    )

    @Provides
    @Singleton
    fun provideBakingRepository(
        dao: BakingDao
    ): BakingRepository = BakingRepositoryImpl(
        dao = dao
    )
}