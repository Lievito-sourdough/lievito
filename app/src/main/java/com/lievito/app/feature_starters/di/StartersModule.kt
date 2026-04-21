package com.lievito.app.feature_starters.di

import android.content.Context
import androidx.room.Room
import com.lievito.app.feature_starters.data.local.dao.FeedingDao
import com.lievito.app.feature_starters.data.local.db.StarterDatabase
import com.lievito.app.feature_starters.data.local.dao.StarterDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object StartersModule {
    @Provides
    @Singleton
    fun ProvideStartersDatabase(
        @ApplicationContext context: Context
    ): StarterDatabase {
        return Room.databaseBuilder(
            context,
            StarterDatabase::class.java,
            "starters_database"
        ).fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    @Provides
    @Singleton
    fun provideStarterDao(database: StarterDatabase): StarterDao {
        return database.starterDao()
    }

    @Provides
    @Singleton
    fun provideFeedingDao(database: StarterDatabase): FeedingDao {
        return database.feedingDao()
    }
}