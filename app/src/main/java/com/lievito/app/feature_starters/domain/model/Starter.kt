package com.lievito.app.feature_starters.domain.model


data class Starter(
    val id: String,
    val name: String,
    val imageUrl: String?,
    val lastTimeFed: Long,
    val feedInterval: Int,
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
