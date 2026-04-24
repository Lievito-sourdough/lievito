package com.lievito.app.feature_starters.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.lievito.app.feature_starters.domain.model.Starter

@Entity(tableName = "starters")
data class StarterEntity (
    @PrimaryKey val key: String,
    @ColumnInfo val last_time_fed: Long?,
    @ColumnInfo val feed_interval: Int,
    @ColumnInfo val image_url: String?,
    @ColumnInfo val starter_name: String,
    @ColumnInfo val flour_type: String,
    @ColumnInfo val default_ratio: String,
    @ColumnInfo val status: String,
    @ColumnInfo val note: String,
    @ColumnInfo val reminder_hour: Int? = null,
    @ColumnInfo val reminder_minute: Int? = null,
    @ColumnInfo val reminder_days: String? = null
)


fun StarterEntity.toDomain() = Starter(
    id = key,
    name = starter_name,
    imageUrl = image_url,
    lastTimeFed = last_time_fed,
    feedInterval = feed_interval,
    flourType = flour_type,
    defaultRatio = default_ratio,
    status = status,
    note = note,
    reminderHour = reminder_hour,
    reminderMinute = reminder_minute,
    reminderDays = reminder_days
)

fun Starter.toEntity() = StarterEntity(
    key = id,
    starter_name = name,
    image_url = imageUrl,
    last_time_fed = lastTimeFed,
    feed_interval = feedInterval,
    flour_type = flourType,
    default_ratio = defaultRatio,
    status = status,
    note = note,
    reminder_hour = reminderHour,
    reminder_minute = reminderMinute,
    reminder_days = reminderDays
)