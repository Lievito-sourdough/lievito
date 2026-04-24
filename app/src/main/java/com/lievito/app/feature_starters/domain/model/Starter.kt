package com.lievito.app.feature_starters.domain.model


data class Starter(
    val id: String,
    val name: String,
    val imageUrl: String?,
    val lastTimeFed: Long?,
    val feedInterval: Int,
    //val feedCount: Int,
    val flourType: String,
    val defaultRatio: String,
    val status: String,
    val note: String,
    val reminderHour: Int?,
    val reminderMinute: Int?,
    val reminderDays: String? = null
)

fun Starter.feedProgress(atTime: Long?): Float {
    val lastFed = lastTimeFed ?: return 0f
    if(atTime == null) return 0f
    val intervalsMs = feedInterval * 60 * 60 * 1000L
    val elapsedTime = atTime - lastFed
    return(elapsedTime.toFloat() / intervalsMs).coerceIn(0f, 1f)
}

fun Starter.formatRemainingTime(atTime: Long?): String{
    if (feedInterval == 0) return "Dormant"

    val lastFed = lastTimeFed ?: return "Not fed yet"
    if(atTime == null) return "Not fed yet"
    val nextFeedingTime = lastFed + (feedInterval * 60 *60 *1000L)
    val remainingMs = nextFeedingTime - atTime
    if(remainingMs <= 0) return "Feed now!"

    val days = remainingMs / (1000 * 60 * 60 * 24)
    val hours = (remainingMs % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60)
    val minutes = (remainingMs % (1000 * 60 * 60))/(1000 * 60)

    return when {
        days > 0 && hours > 0 -> "Feed in ${days}d ${hours}h"
        days > 0 -> "Feed in ${days}d"
        hours > 0 -> "Feed in ${hours}h ${minutes}m"
        else -> "Feed in ${minutes}m"
    }
}

fun Starter.formatLastFed(atTime: Long?): String {
    val lastFed = lastTimeFed ?: return "Not fed yet"
    if(atTime == null) return "Not fed yet"

    val elapsedMs = atTime - lastFed

    val minutes = elapsedMs / (1000 * 60)
    val hours = elapsedMs / (1000 * 60 * 60)
    val days = elapsedMs / (1000 * 60 * 60 * 24)

    return when {
        minutes < 1  -> "Just now"
        hours < 1    -> "${minutes}m ago"
        days < 1     -> "${hours}h ago"
        else         -> "${days}d ago"
    }
}
