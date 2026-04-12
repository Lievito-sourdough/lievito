package com.lievito.app.core.util

import java.time.Duration
import java.time.Instant
import java.time.OffsetDateTime

object DateUtils {
    fun formatRelativeTime(timestamp: String): String {
        return try {
            val past = OffsetDateTime.parse(timestamp).toInstant()
            val now = Instant.now()
            val duration = Duration.between(past, now)
            val seconds = duration.toMillis() / 1000

            when {
                seconds < 60 -> "just now"
                seconds < 3600 -> "${seconds / 60}m ago"
                seconds < 86400 -> "${seconds / 3600}h ago"
                seconds < 604800 -> "${seconds / 86400}d ago"
                seconds < 2592000 -> "${seconds / 604800}w ago"
                seconds < 31536000 -> "${seconds / 2592000}mo ago"
                else -> "${seconds / 31536000}y ago"
            }
        } catch (e: Exception) {
            timestamp
        }
    }
}
