package com.lievito.app.feature_starters.domain.model


data class Starter(
    val id: String,
    val name: String,
    val imageUrl: String?,
    val lastTimeFed: Long,
    val feedInterval: Int,
    val feedCount: Int,
    val flourType: String,
    val defaultRatio: String,
    val status: String,
    val note: String?,
)

fun Starter.feedProgress(atTime: Long): Float {
    val intervalsMs = feedInterval * 60 * 60 * 1000L
    val elapsedTime = atTime - lastTimeFed
    return(elapsedTime.toFloat() / intervalsMs).coerceIn(0f, 1f)
}

fun Starter.formatRemainingTime(atTime: Long): String{
    val nextFeedingTime = lastTimeFed + (feedInterval * 60 *60 *1000L)
    val remainingMs = nextFeedingTime - atTime
    if(remainingMs <= 0) return "Feed now!"

    val hours = remainingMs / (1000*60*60)
    val minutes = (remainingMs % (1000 * 60 * 60))/(1000 * 60)

    return if(hours > 0) "Feed in ${hours}h ${minutes}m" else "Feed in ${minutes}m"
}

fun Starter.formatLastFed(atTime: Long): String {
    val elapsedMs = atTime - lastTimeFed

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
