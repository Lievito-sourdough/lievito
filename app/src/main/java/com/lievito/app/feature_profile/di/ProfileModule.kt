package com.lievito.app.feature_profile.di

import com.lievito.app.feature_profile.data.network.source.ProfileRemoteDataSource
import com.lievito.app.feature_profile.data.repository.ProfileRepositoryImpl
import com.lievito.app.feature_profile.domain.repository.ProfileRepository
import com.lievito.app.feature_profile.domain.usecase.GetProfileUseCase
import com.lievito.app.feature_profile.domain.usecase.SearchProfilesUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ProfileModule {

    @Provides
    @Singleton
    fun provideProfileRemoteDataSource(
        supabaseClient: SupabaseClient
    ): ProfileRemoteDataSource {
        return ProfileRemoteDataSource(supabaseClient)
    }

    @Provides
    @Singleton
    fun provideProfileRepository(
        remoteDataSource: ProfileRemoteDataSource
    ): ProfileRepository {
        return ProfileRepositoryImpl(remoteDataSource)
    }

    @Provides
    @Singleton
    fun provideGetProfileUseCase(
        repository: ProfileRepository
    ): GetProfileUseCase {
        return GetProfileUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideSearchProfilesUseCase(
        repository: ProfileRepository
    ): SearchProfilesUseCase {
        return SearchProfilesUseCase(repository)
    }
}
