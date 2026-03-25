package com.lievito.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.lievito.app.domain.usecase.ValidateSessionUseCase
import com.lievito.app.ui.navigation.LievitoNavHost
import com.lievito.app.ui.theme.LievitoTheme
import dagger.hilt.android.AndroidEntryPoint
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.handleDeeplinks
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    @Inject
    lateinit var supabaseClient: SupabaseClient
    
    @Inject
    lateinit var validateSessionUseCase: ValidateSessionUseCase
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Handle deep links when app is launched via URL
        handleDeeplink(intent)
        
        setContent {
            LievitoTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    LievitoNavHost(
                        supabaseClient = supabaseClient,
                        validateSessionUseCase = validateSessionUseCase
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Handle deep links when app is already running and receives URL
        handleDeeplink(intent)
    }
    
    private fun handleDeeplink(intent: Intent?) {
        intent?.data?.let { uri ->
            android.util.Log.d("MainActivity", "Deep link received: $uri")
            try {
                supabaseClient.handleDeeplinks(intent)
                android.util.Log.d("MainActivity", "Deep link processed successfully")
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "Deep link error: ${e.message}")
            }
        }
    }
}