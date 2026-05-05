package com.lievito.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.lievito.app.core.data.notification.FcmTokenManager
import com.lievito.app.core.presentation.navigation.LievitoNavHost
import com.lievito.app.core.presentation.navigation.Screen
import com.lievito.app.core.presentation.navigation.bottomBarAllowlist
import com.lievito.app.core.presentation.navigation.components.LievitoNavigationBar
import com.lievito.app.core.presentation.overlay.DebugOverlay
import com.lievito.app.core.presentation.theme.LievitoTheme
import com.lievito.app.feature_onboarding.domain.usecase.ValidateSessionUseCase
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

    @Inject
    lateinit var fcmTokenManager: FcmTokenManager

    private var pendingDeepLink: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        pendingDeepLink = intent?.data?.toString()
        Log.d("MainActivity", "Initial deep link: $pendingDeepLink")

        processDeepLink(intent)
        fcmTokenManager.requestPermission(this)

        setContent {
            LievitoTheme {
                val navController = rememberNavController()
                var pendingDebugRoute by remember { mutableStateOf<String?>(null) }
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                LaunchedEffect(pendingDebugRoute) {
                    pendingDebugRoute?.let { route ->
                        navController.navigate(route) {
                            popUpTo(0) { inclusive = true }
                        }
                        pendingDebugRoute = null
                    }
                }

                val bottomBarVisible = currentRoute?.let { route ->
                    bottomBarAllowlist.any { route.startsWith(it) }
                } == true

                Scaffold(
                    bottomBar = {
                        if (bottomBarVisible) {
                            LievitoNavigationBar(navController = navController)
                        }
                    }
                ) { padding ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        Surface(modifier = Modifier.fillMaxSize()) {
                            LievitoNavHost(
                                navController = navController,
                                modifier = if (bottomBarVisible) Modifier.padding(padding) else Modifier,
                                bottomBarVisible = bottomBarVisible,
                                supabaseClient = supabaseClient,
                                validateSessionUseCase = validateSessionUseCase,
                                pendingDeepLink = pendingDeepLink,
                                onDeepLinkHandled = { pendingDeepLink = null }
                            )
                        }

                        DebugOverlay(
                            onNavigateToDebugMenu = {
                                pendingDebugRoute = Screen.Debug.MENU
                            }
                        )
                    }
                }
            }
        }
    }

    private fun processDeepLink(intent: Intent) {
        val deepLink = intent.data?.toString()
        Log.d("MainActivity", "Processing deep link: $deepLink")

        if (deepLink != null) {
            try {
                supabaseClient.handleDeeplinks(intent)
                Thread.sleep(500)
                val session = supabaseClient.auth.currentSessionOrNull()
                Log.d("MainActivity", "Deep link processed, session: ${session?.user?.id}")
            } catch (e: Exception) {
                Log.e("MainActivity", "Error processing deep link: ${e.message}", e)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val deepLink = intent.data?.toString()
        Log.d("MainActivity", "New deep link: $deepLink")

        pendingDeepLink = deepLink
        processDeepLink(intent)

        recreate()
    }
}