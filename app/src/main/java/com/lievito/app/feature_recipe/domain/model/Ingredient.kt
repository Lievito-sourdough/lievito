package com.lievito.app.feature_recipe.domain.model

/**
 * Data class for an ingredient.
 * Has fields for both grams and mL, (solids/fluids)
 * Stores everything in metric, but it can be converted to other units frontend
 * @param isFlexible flag is for quantities such as " a pinch of salt".
 * @param percentage field is for https://www.kingarthurbaking.com/pro/reference/bakers-percentage
 */
data class Ingredient(
    val id: String,
    val name: String,
    val grams: Float?,
    val milliliters: Float?,
    val percentage: Float?,
    val isFlexible: Boolean,
    val displayOrder: Int
)
