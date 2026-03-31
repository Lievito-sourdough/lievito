package com.lievito.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.lievito.app.core.presentation.navigation.Screen
import com.lievito.app.feature_onboarding.domain.usecase.ValidateSessionUseCase
import com.lievito.app.core.presentation.navigation.LievitoNavHost
import com.lievito.app.core.presentation.theme.LievitoTheme
import dagger.hilt.android.AndroidEntryPoint
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.handleDeeplinks
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    @Inject
    lateinit var supabaseClient: SupabaseClient
    
    @Inject
    lateinit var validateSessionUseCase: ValidateSessionUseCase
    
    private var pendingDeepLink: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Process deep link immediately to establish session
        pendingDeepLink = intent?.data?.toString()
        Log.d("MainActivity", "Initial deep link: $pendingDeepLink")
        
        processDeepLink(intent)
        
        setContent {
            LievitoTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    LievitoNavHost(
                        supabaseClient = supabaseClient,
                        validateSessionUseCase = validateSessionUseCase,
                        pendingDeepLink = pendingDeepLink,
                        onDeepLinkHandled = { pendingDeepLink = null }
                    )
                }
            }
        }
    }

    private fun processDeepLink(intent: Intent) {
        val deepLink = intent?.data?.toString()
        Log.d("MainActivity", "Processing deep link: $deepLink")
        
        if (deepLink != null) {
            try {
                supabaseClient.handleDeeplinks(intent)
                Thread.sleep(500) // Wait for session to be set
                val session = supabaseClient.auth.currentSessionOrNull()
                Log.d("MainActivity", "Deep link processed, session: ${session?.user?.id}")
            } catch (e: Exception) {
                Log.e("MainActivity", "Error processing deep link: ${e.message}", e)
            }
        }
    }
    
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val deepLink = intent?.data?.toString()
        Log.d("MainActivity", "New deep link: $deepLink")
        
        // Update pending deep link and process it
        pendingDeepLink = deepLink
        processDeepLink(intent)
        
        // Force recomposition by updating a state that triggers recomposition
        // The easiest way is to recreate the activity or use a shared flow
        // But here we can just let the Compose state handle it - the pendingDeepLink
        // will be read on the next recomposition
        recreate()
    }
}