package com.lievito.app.feature_baking.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Data class representing a baking recipe.
 */
@Entity(tableName = "baking")
data class BakingEntity(
    @PrimaryKey val id: String,
    @ColumnInfo val recipeId: String?,
    @ColumnInfo val portions: Float,
    @ColumnInfo val starterId: String?,
    @ColumnInfo val currentStepIndex: Int = 0,
    @ColumnInfo(name = "completed_steps") val completedSteps: String = "",
    @ColumnInfo val timerEndTimestamp: Long? = null,
    @ColumnInfo val timerStepIndex: Int? = null,
    @ColumnInfo val timerInitialSeconds: Int? = null,
    @ColumnInfo val isCompleted: Boolean = false,
)