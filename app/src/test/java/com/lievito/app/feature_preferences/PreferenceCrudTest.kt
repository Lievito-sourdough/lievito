package com.lievito.app.feature_preferences

import com.lievito.app.feature_preferences.domain.model.Preference
import com.lievito.app.feature_preferences.domain.repository.PreferenceRepository
import com.lievito.app.feature_preferences.domain.usecase.DeletePreferenceUseCase
import com.lievito.app.feature_preferences.domain.usecase.ReadPreferenceUseCase
import com.lievito.app.feature_preferences.domain.usecase.UpsertPreferenceUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class PreferenceCrudTest {
    // Mock the repository, not the UseCases
    private lateinit var repository: PreferenceRepository

    // The UseCases we want to test
    private lateinit var upsertUseCase: UpsertPreferenceUseCase
    private lateinit var deleteUseCase: DeletePreferenceUseCase
    private lateinit var readUseCase: ReadPreferenceUseCase

    // Dummy data for testing
    private val testKey = "theme_mode"
    private val testPreference = mock<Preference>() // Mocking the model, or use a real instance: Preference(id = 1, ...)

    @BeforeEach
    fun setup() {
        repository = mock()

        upsertUseCase = UpsertPreferenceUseCase(repository)
        deleteUseCase = DeletePreferenceUseCase(repository)
        readUseCase = ReadPreferenceUseCase(repository)
    }

    @Test
    suspend fun `Upsert returns success`() {
        whenever(repository.upsertPreference(any())).thenReturn(flowOf(true))
        val result = upsertUseCase(testPreference).first()
        assertTrue(result)
        verify(repository).upsertPreference(testPreference)
    }

    @Test
    suspend fun `Delete omits false when failed`() {
        // Arrange
        whenever(repository.deletePreference(any())).thenReturn(flowOf(false))

        // Act
        val result = deleteUseCase(testKey).first()

        // Assert
        assertFalse(result)
        verify(repository).deletePreference(testKey)
    }

    @Test
    suspend fun `Delete omits true when deleted`() {
        // Arrange
        whenever(repository.deletePreference(any())).thenReturn(flowOf(true))

        // Act
        val result = deleteUseCase(testKey).first()

        // Assert
        assertTrue(result)
        verify(repository).deletePreference(testKey)
    }

    @Test
    suspend fun `Get returns none`() {
        // Arrange
        whenever(repository.readPreference(any())).thenReturn(flowOf(null))

        // Act
        val result = readUseCase(testKey).first()

        // Assert
        assertNull(result)
        verify(repository).readPreference(testKey)
    }

    @Test
    suspend fun `Get returns preference`() {
        // Arrange
        whenever(repository.readPreference(any())).thenReturn(flowOf(testPreference))

        // Act
        val result = readUseCase(testKey).first()

        // Assert
        assertEquals(testPreference, result)
        verify(repository).readPreference(testKey)
    }

    @Test
    fun `CRUD works as expected`() = runTest {
        whenever(repository.upsertPreference(any())).thenReturn(flowOf(true))
        whenever(repository.readPreference(any())).thenReturn(flowOf(testPreference))
        whenever(repository.deletePreference(any())).thenReturn(flowOf(true))

        val upsertResult = upsertUseCase(testPreference).first()
        assertTrue(upsertResult)

        val readResult = readUseCase(testKey).first()
        assertEquals(testPreference, readResult)

        val deleteResult = deleteUseCase(testKey).first()
        assertTrue(deleteResult)
    }
}