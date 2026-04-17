package com.lievito.app.feature_starters.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.lievito.app.feature_starters.domain.model.Starter
import java.sql.Timestamp

@Entity(tableName = "starters")
data class StarterEntity (
    @PrimaryKey val key: String,
    @ColumnInfo val last_time_fed: Long,
    @ColumnInfo val feed_interval: Int,
    @ColumnInfo val image_url: String?,
    @ColumnInfo val starter_name: String,
    @ColumnInfo val feed_count: Int,
    @ColumnInfo val flour_type: String,
    @ColumnInfo val default_ratio: String,
    @ColumnInfo val status: String,
    @ColumnInfo val note: String?,
)


fun StarterEntity.toDomain() = Starter(
    id = key,
    name = starter_name,
    imageUrl = image_url,
    lastTimeFed = last_time_fed,
    feedInterval = feed_interval,
    feedCount = feed_count,
    flourType = flour_type,
    defaultRatio = default_ratio,
    status = status,
    note = note
)

fun Starter.toEntity() = StarterEntity(
    key = id,
    starter_name = name,
    image_url = imageUrl,
    last_time_fed = lastTimeFed,
    feed_interval = feedInterval,
    feed_count = feedCount,
    flour_type = flourType,
    default_ratio = defaultRatio,
    status = status,
    note = note
)