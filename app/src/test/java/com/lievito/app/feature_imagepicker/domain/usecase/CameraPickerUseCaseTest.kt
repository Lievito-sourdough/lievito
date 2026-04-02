package com.lievito.app.feature_imagepicker.domain.usecase

import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import app.cash.turbine.test
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_imagepicker.domain.model.ImagePickerResult
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock

class CameraPickerUseCaseTest {
    private lateinit var useCase: CameraPickerUseCase
    private val mockCameraLauncher: ActivityResultLauncher<Uri> = mock()

    @BeforeEach
    fun setup() {
        useCase = CameraPickerUseCase(
            cameraLauncher = mockCameraLauncher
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
        val testUri: Uri = mock()
        
        useCase().test {
            useCase.launch(testUri)
            val result = awaitItem()
            assertTrue(result is Resource.Loading, "Should emit Loading, got: $result")
        }
    }

    @Test
    fun `onImageCaptured emits Success with Single result`() = runTest {
        val testUri: Uri = mock()
        
        useCase().test {
            useCase.onImageCaptured(testUri)
            val result = awaitItem()
            assertTrue(result is Resource.Success, "Should emit Success, got: $result")
            val success = result as Resource.Success
            assertTrue(success.data is ImagePickerResult.Single, "Should be Single result")
            assertEquals(testUri, (success.data as ImagePickerResult.Single).uri)
        }
    }
}