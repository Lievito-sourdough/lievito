package com.lievito.app.feature_preferences

import com.lievito.app.feature_preferences.data.local.entity.PreferenceEntity
import com.lievito.app.feature_preferences.data.mapper.toDomain
import com.lievito.app.feature_preferences.data.mapper.toEntity
import com.lievito.app.feature_preferences.domain.model.Preference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test


class PreferenceMappingTest {
    @Test
    fun `toDomain maps entity to domain`() {
        val entity = PreferenceEntity(
            key = "notifications_enabled",
            value = "true"
        )

        val result = entity.toDomain()

        assertEquals(result,
            Preference(
                key = "notifications_enabled",
                value = "true"
            )
        )
    }

    @Test
    fun `toEntity maps domain to entity`() {
        val model = Preference(
            key = "theme",
            value = "dark"
        )

        val result = model.toEntity()

        assertEquals( result,
            PreferenceEntity(
                key = "theme",
                value = "dark"
            )
        )
    }


}