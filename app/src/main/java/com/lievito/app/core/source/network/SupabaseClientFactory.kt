package com.lievito.app.core.source.network

import android.util.Log
import com.lievito.app.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

object SupabaseClientFactory {
    private const val TAG = "SupabaseClientFactory"

    fun create(): SupabaseClient {
        Log.d(TAG, "Creating SupabaseClient with URL: ${BuildConfig.SUPABASE_URL}")
        
        return createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        ) {
            install(Auth) {
                scheme = "lievito"
                host = "login-callback"
                alwaysAutoRefresh = true
            }
            install(Postgrest)
            install(Storage)
        }
    }
}