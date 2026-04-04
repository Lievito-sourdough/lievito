package com.lievito.app.feature_preferences.data.mapper

import com.lievito.app.feature_preferences.data.local.entity.PreferenceEntity
import com.lievito.app.feature_preferences.domain.model.Preference

fun PreferenceEntity.toDomain(): Preference {
    return Preference(
        key = key,
        value = value
    )
}

fun Preference.toEntity(): PreferenceEntity {
    return PreferenceEntity(
        key = key,
        value = value
    )
}