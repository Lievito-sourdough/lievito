package com.lievito.app.feature_profile.di

import com.lievito.app.feature_followers.domain.usecase.GetFollowedIdsUseCase
import com.lievito.app.feature_profile.data.network.source.ProfileRemoteDataSource
import com.lievito.app.feature_profile.data.repository.ProfileRepositoryImpl
import com.lievito.app.feature_profile.domain.repository.ProfileRepository
import com.lievito.app.feature_profile.domain.usecase.DeleteAccountUseCase
import com.lievito.app.feature_profile.domain.usecase.GetProfileUseCase
import com.lievito.app.feature_profile.domain.usecase.SearchProfilesUseCase
import com.lievito.app.feature_profile.domain.usecase.UpdateProfileUseCase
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
        repository: ProfileRepository,
        getFollowedIdsUseCase: GetFollowedIdsUseCase
    ): SearchProfilesUseCase {
        return SearchProfilesUseCase(repository, getFollowedIdsUseCase)
    }

    @Provides
    @Singleton
    fun provideDeleteAccountUseCase(
        repository: ProfileRepository,
        supabaseClient: SupabaseClient
    ): DeleteAccountUseCase {
        return DeleteAccountUseCase(repository, supabaseClient)
    }

    @Provides
    @Singleton
    fun provideUpdateProfileUseCase(
        repository: ProfileRepository
    ): UpdateProfileUseCase {
        return UpdateProfileUseCase(repository)
    }
}
