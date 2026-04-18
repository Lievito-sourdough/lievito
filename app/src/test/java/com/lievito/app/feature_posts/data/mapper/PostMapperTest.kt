package com.lievito.app.feature_posts.data.mapper

import com.lievito.app.feature_posts.data.network.dto.PostDto
import com.lievito.app.feature_posts.domain.model.Post
import com.lievito.app.feature_posts.domain.model.User
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class PostMapperTest {

    @Test
    fun `toDomain should map PostDto to Post correctly`() {
        val dto = PostDto(
            id = "1",
            title = "Title",
            content = "Content",
            createdAt = "2023-01-01",
            media = listOf("url1"),
            likesCount = 10,
            commentCount = 5
        )

        val domain = dto.toDomain()

        assertEquals("1", domain.id)
        assertEquals("Title", domain.title)
        assertEquals("Content", domain.content)
        assertEquals(10, domain.likesCount)
        assertEquals(5, domain.commentsCount)
        assertEquals(listOf("url1"), domain.images)
        // isLikedByMe is not in DTO yet, should default to false
        assertEquals(false, domain.isLikedByMe)
    }

    @Test
    fun `toCreateDto should not include id if it is empty`() {
        val domain = Post(
            id = "",
            title = "New",
            content = "Content",
            createdAt = "",
            updatedAt = "",
            author = User("u1", "", "", ""),
            commentsCount = 0,
            likesCount = 0,
            images = emptyList()
        )

        val createDto = domain.toCreateDto()

        assertNull(createDto.id)
        assertEquals("New", createDto.title)
    }

    @Test
    fun `toCreateDto should include id if it is present`() {
        val domain = Post(
            id = "existing-id",
            title = "Update",
            content = "Content",
            createdAt = "",
            updatedAt = "",
            author = User("u1", "", "", ""),
            commentsCount = 0,
            likesCount = 0,
            images = emptyList()
        )

        val createDto = domain.toCreateDto()

        assertEquals("existing-id", createDto.id)
    }
}
