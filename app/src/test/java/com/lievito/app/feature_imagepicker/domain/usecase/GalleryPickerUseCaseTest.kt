package com.lievito.app.feature_imagepicker.domain.usecase

import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import app.cash.turbine.test
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_imagepicker.domain.model.ImagePickerResult
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock

class GalleryPickerUseCaseTest {
    private lateinit var useCase: GalleryPickerUseCase
    private val mockGalleryLauncher: ActivityResultLauncher<PickVisualMediaRequest> = mock()

    @BeforeEach
    fun setup() {
        useCase = GalleryPickerUseCase(
            galleryLauncher = mockGalleryLauncher
        )
    }

    @Test
    fun `onPickerCancelled emits Error`() = runTest {
        useCase().test {
            useCase.onPickerCancelled()
            val result = awaitItem()
            assertTrue(result is Resource.Error, "Should emit Error, got: $result")
        }
    }

    @Test
    fun `launch emits Loading`() = runTest {
        useCase().test {
            useCase.launch()
            val result = awaitItem()
            assertTrue(result is Resource.Loading, "Should emit Loading, got: $result")
        }
    }

    @Test
    fun `onImageSelected emits Success with Single result`() = runTest {
        val testUri: Uri = mock()
        
        useCase().test {
            useCase.onImageSelected(testUri)
            val result = awaitItem()
            assertTrue(result is Resource.Success, "Should emit Success, got: $result")
            val success = result as Resource.Success
            assertTrue(success.data is ImagePickerResult.Single, "Should be Single result")
            assertEquals(testUri, (success.data as ImagePickerResult.Single).uri)
        }
    }

    @Test
    fun `onMultipleImagesSelected emits Success with Multiple result`() = runTest {
        val testUri1: Uri = mock()
        val testUri2: Uri = mock()
        val testUris = listOf(testUri1, testUri2)
        
        useCase().test {
            useCase.onMultipleImagesSelected(testUris)
            val result = awaitItem()
            assertTrue(result is Resource.Success, "Should emit Success, got: $result")
            val success = result as Resource.Success
            assertTrue(success.data is ImagePickerResult.Multiple, "Should be Multiple result")
            assertEquals(testUris, (success.data as ImagePickerResult.Multiple).uris)
        }
    }
}