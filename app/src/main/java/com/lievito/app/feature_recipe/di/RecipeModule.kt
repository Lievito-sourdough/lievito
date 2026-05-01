package com.lievito.app.feature_recipe.di

import com.lievito.app.feature_recipe.data.repository.RecipeRatingRepositoryImpl
import com.lievito.app.feature_recipe.data.repository.RecipeRepositoryImpl
import com.lievito.app.feature_recipe.domain.repository.RecipeRatingRepository
import com.lievito.app.feature_recipe.domain.repository.RecipeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RecipeModule {

    @Binds
    @Singleton
    abstract fun bindRecipeRepository(
        recipeRepositoryImpl: RecipeRepositoryImpl
    ): RecipeRepository

    @Binds
    @Singleton
    abstract fun bindRecipeRatingRepository(
        recipeRatingRepositoryImpl: RecipeRatingRepositoryImpl
    ): RecipeRatingRepository
}

