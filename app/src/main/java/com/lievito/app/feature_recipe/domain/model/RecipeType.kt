package com.lievito.app.feature_recipe.domain.model

/**
 * Type of recipe determining its content and requirements.
 */
enum class RecipeType {
    /**
     * Recipe for creating and maintaining a sourdough starter.
     * Contains feeding schedule, flour types, and maintenance tips.
     */
    STARTER,

    /**
     * Recipe that uses an existing sourdough starter.
     * References a starter that must be maintained separately.
     */
    SOURDOUGH,

    /**
     * General bread recipe (yeasted breads, quick breads, etc.).
     * Does not require a sourdough starter.
     */
    BREAD
}

/**
 * Types of flour that can be used in recipes.
 * TODO: figure out what we actually want here more specifically
 */
enum class FlourType {
    ALL_PURPOSE,
    BREAD_FLOUR,
    WHOLE_WHEAT,
    RYE,
    TIPO_00,
    SEMOLINA,
    SPELT,
    EINKORN,
    OTHER
}
