package com.lievito.app.feature_baking.data.mapper

import com.lievito.app.feature_baking.data.local.entity.BakingEntity
import com.lievito.app.feature_baking.domain.model.Baking

/**
 * Extension functions for mapping between the data layer and the domain layer.
 */
fun BakingEntity.toDomain(): Baking {
    return Baking(
        id = id,
        recipeId = recipeId,
        portions = portions,
        starterId = starterId,
        currentStepIndex = currentStepIndex,
        completedSteps = completedSteps
            .takeIf { it.isNotEmpty() }
            ?.split(",")
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?: emptySet(),
        timerEndTimestamp = timerEndTimestamp,
        timerStepIndex = timerStepIndex,
        timerInitialSeconds = timerInitialSeconds,
        isCompleted = isCompleted
    )
}

fun Baking.toEntity(): BakingEntity {
    return BakingEntity(
        id = id,
        recipeId = recipeId,
        portions = portions,
        starterId = starterId,
        currentStepIndex = currentStepIndex,
        completedSteps = completedSteps.joinToString(","),
        timerEndTimestamp = timerEndTimestamp,
        timerStepIndex = timerStepIndex,
        timerInitialSeconds = timerInitialSeconds,
        isCompleted = isCompleted
    )
}