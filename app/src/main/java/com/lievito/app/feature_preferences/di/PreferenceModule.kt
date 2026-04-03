package com.lievito.app.feature_preferences.di

import android.content.Context
import androidx.room.Room
import com.lievito.app.feature_preferences.data.local.dao.PreferenceDao
import com.lievito.app.feature_preferences.data.local.db.PreferenceDatabase
import com.lievito.app.feature_preferences.data.repository.PreferenceRepositoryImpl
import com.lievito.app.feature_preferences.domain.repository.PreferenceRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PreferenceModule {
    @Provides
    @Singleton
    fun providePreferenceDatabase(
        @ApplicationContext context: Context
    ): PreferenceDatabase {
        return Room.databaseBuilder(
            context,
            PreferenceDatabase::class.java,
            "preference_database"
        ).build()
    }

    @Provides
    fun providePreferenceDao(
        db: PreferenceDatabase
    ): PreferenceDao = db.preferenceDao()

    @Provides
    @Singleton
    fun providePreferenceRepository(
        dao: PreferenceDao
    ): PreferenceRepository {
        return PreferenceRepositoryImpl(dao)
    }
}