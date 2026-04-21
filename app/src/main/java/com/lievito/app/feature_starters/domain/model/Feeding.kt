package com.lievito.app.feature_starters.domain.model

data class Feeding(
    val id: String,
    val starterId: String,
    val feedingTime: Long,
    val feedingRatio: String
)