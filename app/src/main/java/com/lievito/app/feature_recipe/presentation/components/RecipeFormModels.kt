package com.lievito.app.feature_recipe.presentation.components

import android.net.Uri
import com.lievito.app.feature_recipe.domain.model.StepType

data class IngredientInput(
    val name: String = "",
    val grams: String = "",
    val milliliters: String = "",
    val percentage: String = "",
    val isFlexible: Boolean = false
)

data class StepInput(
    val title: String = "",
    val instruction: String = "",
    val duration: String = "",
    val stepType: StepType = StepType.OTHER,
    val imageUri: Uri? = null
)
