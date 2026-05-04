package com.lievito.app.feature_recipe.data.repository

import com.lievito.app.feature_recipe.domain.model.Recipe
import com.lievito.app.feature_recipe.domain.model.RecipeFilters
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.concurrent.atomic.AtomicReference

/**
 * Data class for cached recipes
 */
data class CachedRecipes(
    val recipes: List<Recipe>,
    val filters: RecipeFilters?,
    val cachedAt: Instant,
    val nextCursor: String?
) {
    fun isExpired(ttlMillis: Long): Boolean {
        return ChronoUnit.MILLIS.between(cachedAt, Instant.now()) > ttlMillis
    }
}

class RecipeCache(
    /**
     * Time to live in milliseconds
     */
    private val ttlMillis: Long = 60_000L
) {
    private val cache = AtomicReference<CachedRecipes?>(null)

    fun get(filters: RecipeFilters?): CachedRecipes? {
        val cached = cache.get() ?: return null

        if (cached.isExpired(ttlMillis)) {
            invalidate()
            return null
        }

        if (!filtersMatch(cached.filters, filters)) {
            return null
        }

        return cached
    }

    fun set(recipes: List<Recipe>, filters: RecipeFilters?, nextCursor: String?) {
        cache.set(
            CachedRecipes(
                recipes = recipes,
                filters = filters,
                cachedAt = Instant.now(),
                nextCursor = nextCursor
            )
        )
    }

    fun invalidate() {
        cache.set(null)
    }

    private fun filtersMatch(cached: RecipeFilters?, requested: RecipeFilters?): Boolean {
        if (cached == null && requested == null) return true
        if (cached == null || requested == null) return false

        return cached.tags == requested.tags &&
                cached.isOfficial == requested.isOfficial &&
                cached.searchQuery == requested.searchQuery &&
                cached.recipeType == requested.recipeType &&
                cached.authorId == requested.authorId
    }

    fun getNextCursor(): String? = cache.get()?.nextCursor
}
