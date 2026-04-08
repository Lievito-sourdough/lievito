package com.lievito.app.feature_recipe.domain.model

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class TagTest {
    @Test
    fun `tag has id and name`() {
        val tag = Tag(
            id = "tag-1",
            name = "Sourdough"
        )

        assertEquals("Sourdough", tag.name)
        assertEquals("tag-1", tag.id)
    }
}
