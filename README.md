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
