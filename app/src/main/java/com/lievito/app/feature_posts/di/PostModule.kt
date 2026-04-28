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

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext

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
        @ApplicationContext context: Context,
        remoteDataSource: PostRemoteDataSource
    ): PostRepository {
        return PostRepositoryImpl(context, remoteDataSource)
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
    fun provideGetPostsByUserUseCase(
        repository: PostRepository
    ): GetPostsByUserUseCase {
        return GetPostsByUserUseCase(repository)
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
    ): UpsertCommentUseCase {
        return UpsertCommentUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideCreateReplyUseCase(
        repository: PostRepository
    ): UpsertReplyUseCase {
        return UpsertReplyUseCase(repository)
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
    fun provideUnlikeCommentUseCase(
        repository: PostRepository
    ): UnlikeCommentUseCase {
        return UnlikeCommentUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideLikePostUseCase(
        repository: PostRepository
    ): LikePostUseCase {
        return LikePostUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideUnlikePostUseCase(
        repository: PostRepository
    ): UnlikePostUseCase {
        return UnlikePostUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideUpsertPostUseCase(
        repository: PostRepository
    ): UpsertPostUseCase {
        return UpsertPostUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideDeletePostUseCase(
        repository: PostRepository
    ): DeletePostUseCase {
        return DeletePostUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideDeleteCommentUseCase(
        repository: PostRepository
    ): DeleteCommentUseCase {
        return DeleteCommentUseCase(repository)
    }
}
