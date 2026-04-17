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
    @ColumnInfo val image_url: String,
    @ColumnInfo val starter_name: String

)


fun StarterEntity.toDomain() = Starter(
    id = key,
    name = starter_name,
    imageUrl = image_url,
    lastTimeFed = last_time_fed,
    feedInterval = feed_interval,
)