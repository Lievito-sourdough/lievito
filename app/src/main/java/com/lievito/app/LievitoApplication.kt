package com.lievito.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class needed by hilt to generate the dependency graph
 * Application object lives for the entire duration of the app process
 */
@HiltAndroidApp
class LievitoApplication : Application() {
    // App wide initialization, analytics, crash reporting etc.
    // Library setup
    // Single ton dependencies
}