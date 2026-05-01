package com.lievito.app.feature_followers.di

import com.lievito.app.feature_followers.data.network.source.FollowerRemoteDataSource
import com.lievito.app.feature_followers.data.repository.FollowRepositoryImpl
import com.lievito.app.feature_followers.domain.repository.FollowRepository
import com.lievito.app.feature_followers.domain.usecase.FollowUseCase
import com.lievito.app.feature_followers.domain.usecase.GetFollowedIdsUseCase
import com.lievito.app.feature_followers.domain.usecase.GetFollowingUseCase
import com.lievito.app.feature_followers.domain.usecase.IsFollowingUseCase
import com.lievito.app.feature_followers.domain.usecase.UnfollowUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FollowModule {
    @Provides
    @Singleton
    fun provideFollowRemoteDataSource(
        supabaseClient: SupabaseClient
    ): FollowerRemoteDataSource {
        return FollowerRemoteDataSource(supabaseClient)
    }

    @Provides
    @Singleton
    fun provideFollowRepository(
        remoteDataSource: FollowerRemoteDataSource
    ): FollowRepository {
        return FollowRepositoryImpl(
            remoteDataSource
        )
    }

    @Provides
    @Singleton
    fun provideFollowUseCase(
        repository: FollowRepository
    ): FollowUseCase {
        return FollowUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideUnfollowUseCase(
        repository: FollowRepository
    ): UnfollowUseCase {
        return UnfollowUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideIsFollowingUseCase(
        repository: FollowRepository
    ): IsFollowingUseCase {
        return IsFollowingUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetFollowedIdsUseCase(
        repository: FollowRepository
    ): GetFollowedIdsUseCase {
        return GetFollowedIdsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetFollowingUseCase(
        repository: FollowRepository
    ): GetFollowingUseCase {
        return GetFollowingUseCase(repository)
    }
}