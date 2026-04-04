package com.lievito.app.feature_preferences.domain.model

data class PreferenceGrouped(
    val preferences: List<Preference>,
    val defaultIndex: Int
) {
    val Length = preferences.size
    val Default = preferences[defaultIndex]
}
