package com.lievito.app.feature_starters.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.lievito.app.feature_starters.domain.model.Feeding

@Entity(tableName = "feedings")
data class FeedingEntity(
    @PrimaryKey val key: String,
    @ColumnInfo val starter_id: String, //fremmednøkkel
    @ColumnInfo val feeding_time: Long,
    @ColumnInfo val feeding_ratio: String,
)


fun FeedingEntity.toDomain() = Feeding(
    id = key,
    starterId = starter_id,
    feedingTime = feeding_time,
    feedingRatio = feeding_ratio
)

fun Feeding.toEntity() = FeedingEntity(
    key = id,
    starter_id = starterId,
    feeding_time = feedingTime,
    feeding_ratio = feedingRatio
)