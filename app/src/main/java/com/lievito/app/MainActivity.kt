package com.lievito.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.lievito.app.feature_onboarding.domain.usecase.ValidateSessionUseCase
import com.lievito.app.core.presentation.navigation.LievitoNavHost
import com.lievito.app.core.presentation.theme.LievitoTheme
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