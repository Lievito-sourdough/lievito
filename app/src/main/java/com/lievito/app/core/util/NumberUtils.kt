package com.lievito.app.core.util

fun formatCount(count: Int): String {
    return when {
        count >= 1_000_000 -> {
            val millions = count / 1_000_000
            if (millions < 10) {
                val decimal = (count % 1_000_000) / 100_000
                if (decimal > 0) "${millions}.${decimal}M" else "${millions}M"
            } else {
                "${millions}M"
            }
        }
        count >= 1_000 -> {
            val thousands = count / 1_000
            if (thousands < 10) {
                val remainder = count % 1_000
                if (remainder >= 100) "${thousands}.${remainder / 100}k" else "${thousands}k"
            } else {
                "${thousands}k"
            }
        }
        else -> count.toString()
    }
}