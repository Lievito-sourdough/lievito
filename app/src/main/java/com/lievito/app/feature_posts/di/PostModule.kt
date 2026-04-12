package com.lievito.app.feature_posts.di

import com.lievito.app.feature_posts.data.network.source.PostRemoteDataSource
import com.lievito.app.feature_posts.data.repository.PostRepositoryImpl
import com.lievito.app.feature_posts.domain.repository.PostRepository
import com.lievito.app.feature_posts.domain.usecase.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PostModule {

    @Provides
    @Singleton
    fun providePostRemoteDataSource(
        supabaseClient: SupabaseClient
    ): PostRemoteDataSource {
        return PostRemoteDataSource(supabaseClient)
    }

    @Provides
    @Singleton
    fun providePostRepository(
        remoteDataSource: PostRemoteDataSource
    ): PostRepository {
        return PostRepositoryImpl(remoteDataSource)
    }

    @Provides
    @Singleton
    fun provideGetPostsUseCase(
        repository: PostRepository
    ): GetPostsUseCase {
        return GetPostsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetDetailedPostUseCase(
        repository: PostRepository
    ): GetDetailedPostUseCase {
        return GetDetailedPostUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetRepliesUseCase(
        repository: PostRepository
    ): GetRepliesUseCase {
        return GetRepliesUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideCreateCommentUseCase(
        repository: PostRepository
    ): CreateCommentUseCase {
        return CreateCommentUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideCreateReplyUseCase(
        repository: PostRepository
    ): CreateReplyUseCase {
        return CreateReplyUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideLikeCommentUseCase(
        repository: PostRepository
    ): LikeCommentUseCase {
        return LikeCommentUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideLikePostUseCase(
        repository: PostRepository
    ): LikePostUseCase {
        return LikePostUseCase(repository)
    }
}
