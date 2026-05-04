import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

val mockitoAgent: Configuration by configurations.creating

fun loadProperties(fileName: String): Properties {
    val props = Properties()
    val file = file(fileName)
    if (file.exists()) {
        file.inputStream().use { props.load(it) }
    }
    return props
}

// Load gradle.properties (build settings, tracked in git)
val gradleProps = loadProperties("../gradle.properties")
// Load local.properties (secrets, gitignored)
val localProps = loadProperties("../local.properties")

android {
    namespace = "com.lievito.app"
    compileSdk = 36

    lint {
        disable += "UnusedMaterial3ScaffoldPaddingParameter"
    }

    defaultConfig {
        applicationId = "com.lievito.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 5
        versionName = "0.5.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // local.properties overrides gradle.properties
        buildConfigField(
            "String",
            "SUPABASE_URL",
            "\"${localProps["SUPABASE_URL"] ?: gradleProps["SUPABASE_URL"]}\""
        )
        buildConfigField(
            "String",
            "SUPABASE_PUBLISHABLE_KEY",
            "\"${localProps["SUPABASE_PUBLISHABLE_KEY"] ?: gradleProps["SUPABASE_PUBLISHABLE_KEY"]}\""
        )
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        create("benchmark") {
            initWith(buildTypes.getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
            isDebuggable = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests.all {
            it.useJUnitPlatform()
            it.jvmArgs("-javaagent:${mockitoAgent.asPath}")
            it.systemProperty(
                "supabase.url",
                localProps["SUPABASE_URL"] ?: gradleProps["SUPABASE_URL"] ?: ""
            )
            it.systemProperty(
                "supabase.key",
                localProps["SUPABASE_PUBLISHABLE_KEY"] ?: gradleProps["SUPABASE_PUBLISHABLE_KEY"]
                ?: ""
            )
            it.systemProperty(
                "test.user.email",
                localProps["TEST_USER_EMAIL"] ?: gradleProps["TEST_USER_EMAIL"] ?: ""
            )
            it.systemProperty(
                "test.user.password",
                localProps["TEST_USER_PASSWORD"] ?: gradleProps["TEST_USER_PASSWORD"] ?: ""
            )
        }
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.ktor.client.android)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(platform(libs.supabase.bom))
    implementation(libs.supabase.auth.kt)
    implementation(libs.supabase.postgrest.kt)
    implementation(libs.supabase.storage.kt)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.androidx.exif)
    implementation(libs.cropkit)
    implementation(libs.androidx.material3)
    ksp(libs.hilt.compiler)

    testImplementation(libs.junit.jupiter)
    testImplementation(libs.mockito.core)
    testImplementation(libs.mockito.kotlin)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(libs.mockito.junit.jupiter)
    testImplementation(platform(libs.supabase.bom))
    testImplementation(libs.supabase.auth.kt)
    testRuntimeOnly(libs.junit.platform.launcher)

    mockitoAgent(libs.mockito.core) { isTransitive = false }

    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // Room (local database)
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    testImplementation(libs.androidx.room.testing)

    // WorkManager (background timer notifications)
    implementation(libs.androidx.work.runtime)
}
