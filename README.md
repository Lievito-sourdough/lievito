# Lievito

Android app with TDD, Supabase authentication, Jetpack Compose, Hilt DI, and clean architecture.

## Setup

### 1. Install dependencies
```bash
./gradlew assembleDebug
```

### 2. Configure Supabase Credentials

Add your Supabase credentials to `gradle.properties` in the project root:

```properties
# Supabase Configuration
# Get these from: https://supabase.com → Your Project → Settings → API
SUPABASE_URL=https://your-project.supabase.co
SUPABASE_ANON_KEY=your-anon-key

# Test user for integration tests
TEST_USER_EMAIL=test@example.com
TEST_USER_PASSWORD=your-test-password
```

**Where to find credentials:**
1. Go to [supabase.com](https://supabase.com)
2. Select your project
3. Go to **Settings** → **API**
4. Copy **Project URL** → `SUPABASE_URL`
5. Copy **anon public** key → `SUPABASE_ANON_KEY`

**Note:** `gradle.properties` is gitignored - never commit credentials!

## Running Tests

```bash
# Run all tests (unit + integration)
./gradlew :app:testDebugUnitTest

# Run only unit tests (mocks - no credentials needed)
# Integration tests will be skipped
```

## Building

```bash
# Debug APK
./gradlew assembleDebug

# Release APK
./gradlew assembleRelease
```

## Architecture

- **Domain Layer**: Interfaces, models, business logic
- **Data Layer**: Implementations, repositories, data sources
- **UI Layer**: Jetpack Compose screens, ViewModels

## Tech Stack

- Kotlin
- Jetpack Compose
- Hilt (DI)
- Supabase (Auth)
- Ktor (HTTP Client)
- JUnit 5 + Mockito + Turbine (Testing)

## Component Architecture Guidelines

This section describes the recommended pattern for creating reusable composable components with proper separation of concerns and TDD support.

### Image Picker Component Example

The Image Picker feature demonstrates a clean architecture pattern for Android Compose components:

```
feature_imagepicker/
├── domain/
│   ├── model/
│   │   └── ImagePickerResult.kt         # Sealed class for result types
│   └── usecase/
│       ├── CameraPickerUseCase.kt       # Business logic for camera
│       └── GalleryPickerUseCase.kt      # Business logic for gallery
└── presentation/
    └── components/
        ├── CameraLauncher.kt            # Composable with remember pattern
        ├── GalleryLauncher.kt            # Composable with remember pattern
        ├── ImagePickerDialog.kt          # Dialog combining both pickers
        └── ImagePickerUtils.kt           # Helper functions
```

#### Key Principles

1. **UseCases for Business Logic**
   - Keep business logic in UseCase classes, not in Composables
   - UseCases expose `Flow<Resource<T>>` for reactive result handling
   - UseCases handle callbacks from ActivityResultLaunchers

2. **Composables with remember Pattern**
   - Composables use `rememberXxxLauncher()` pattern returning a State class
   - State class contains `flow` (for collecting results) and `launch` (trigger action)
   - Permissions are handled in the composable, not the use case

3. **State Classes**
   ```kotlin
   data class CameraPickerState(
       val flow: Flow<Resource<ImagePickerResult>>,
       val launch: () -> Unit
   )
   ```

4. **Resource Wrapper for Results**
   ```kotlin
   sealed class Resource<out T> {
       data object Loading : Resource<Nothing>()
       data class Success<T>(val data: T) : Resource<T>()
       data class Error(val message: String) : Resource<Nothing>()
   }
   ```

5. **Documentation**
   - All public composables should have KDoc with usage examples
   - Show how to collect the flow and handle results

#### Usage Example

```kotlin
// In your composable
val cameraState = rememberCameraLauncher()
val galleryState = rememberGalleryLauncher()

// Collect results
LaunchedEffect(Unit) {
    cameraState.flow.collect { result ->
        when (result) {
            is Resource.Loading -> { /* show loading */ }
            is Resource.Success -> {
                val uri = (result.data as ImagePickerResult.Single).uri
                // handle image
            }
            is Resource.Error -> { /* show error */ }
        }
    }
}

// Trigger camera
Button(onClick = { cameraState.launch() }) {
    Text("Take Photo")
}
```

### TDD Testing

UseCases are tested with unit tests using mocks:

```kotlin
class CameraPickerUseCaseTest {
    private lateinit var useCase: CameraPickerUseCase
    private val mockCameraLauncher: ActivityResultLauncher<Uri> = mock()

    @BeforeEach
    fun setup() {
        useCase = CameraPickerUseCase(cameraLauncher = mockCameraLauncher)
    }

    @Test
    fun `onPickerCancelled emits Error`() = runTest {
        useCase().test {
            useCase.onPickerCancelled()
            val result = awaitItem()
            assertTrue(result is Resource.Error)
        }
    }
}
```

Key testing libraries:
- **Turbine** - For testing Flows (`test { ... }`)
- **Mockito Kotlin** - For mocking launchers
- **Kotlinx Coroutines Test** - For runTest

### Debug Menu

Debug screens are located in `core/debug/presentation/screens/` and are only included in debug builds.

**Accessing Debug Menu:**
- Tap the version number in the bottom-right corner 5 times on any screen
- Works regardless of login state

**Debug Screens:**
- `DebugMenuScreen` - Entry point with navigation options
- `ImagePickerTestScreen` - Test screen for image picker functionality

The debug menu is implemented via `DebugOverlay` in `core/presentation/overlay/` which renders on top of all screens. It uses `BuildConfig.DEBUG` to ensure debug code is never included in release builds.
