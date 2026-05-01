package com.lievito.app.feature_onboarding.di

import android.content.Context
import com.lievito.app.feature_onboarding.domain.usecase.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object OnboardingModule {

    @Provides
    @Singleton
    fun provideLoginUseCase(supabaseClient: SupabaseClient): LoginUseCase {
        return LoginUseCase(supabaseClient)
    }

    @Provides
    @Singleton
    fun provideLogoutUseCase(supabaseClient: SupabaseClient): LogoutUseCase {
        return LogoutUseCase(supabaseClient)
    }

    @Provides
    @Singleton
    fun provideSignupUseCase(supabaseClient: SupabaseClient): SignupUseCase {
        return SignupUseCase(supabaseClient)
    }

    @Provides
    @Singleton
    fun provideCheckUsernameUseCase(supabaseClient: SupabaseClient): CheckUsernameUseCase {
        return CheckUsernameUseCase(supabaseClient)
    }

    @Provides
    @Singleton
    fun provideCreateProfileUseCase(supabaseClient: SupabaseClient): CreateProfileUseCase {
        return CreateProfileUseCase(supabaseClient)
    }

    @Provides
    @Singleton
    fun provideResetPasswordUseCase(supabaseClient: SupabaseClient): ResetPasswordUseCase {
        return ResetPasswordUseCase(supabaseClient)
    }

    @Provides
    @Singleton
    fun provideForgotPasswordUseCase(supabaseClient: SupabaseClient): ForgotPasswordUseCase {
        return ForgotPasswordUseCase(supabaseClient)
    }

    @Provides
    @Singleton
    fun provideValidateSessionUseCase(supabaseClient: SupabaseClient): ValidateSessionUseCase {
        return ValidateSessionUseCase(supabaseClient)
    }

    @Provides
    @Singleton
    fun provideUploadProfilePictureUseCase(
        supabaseClient: SupabaseClient,
        @ApplicationContext context: Context
    ): UploadProfilePictureUseCase {
        return UploadProfilePictureUseCase(supabaseClient, context)
    }
}