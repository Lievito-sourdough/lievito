package com.lievito.app.feature_baking.domain.model

data class Baking(
    val id: String,
    val recipeId: String?,
    val portions: Float,
    val starterId: String?,
    val currentStepIndex: Int = 0,
    val completedSteps: Set<Int> = emptySet(),
    val timerEndTimestamp: Long? = null,
    val timerStepIndex: Int? = null,
    val isCompleted: Boolean = false,
)