package com.lievito.app.core.data.notification

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessaging
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.Serializable
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class FcmProfileDto(
    val id: String,
    val fcm_token: String
)

@Singleton
class FcmTokenManager @Inject constructor(
    private val supabase: SupabaseClient
) {
    private val TAG = "FcmTokenManager"

    fun requestPermission(activity: ComponentActivity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permission = Manifest.permission.POST_NOTIFICATIONS
            if (ContextCompat.checkSelfPermission(activity, permission) != PackageManager.PERMISSION_GRANTED) {
                activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
                    if (isGranted) {
                        Log.d(TAG, "Notification permission granted")
                        syncToken()
                    } else {
                        Log.d(TAG, "Notification permission denied")
                    }
                }.launch(permission)
            } else {
                syncToken()
            }
        } else {
            syncToken()
        }
    }

    fun syncToken() {
        val userId = supabase.auth.currentSessionOrNull()?.user?.id ?: return
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val token = FirebaseMessaging.getInstance().token.await()
                Log.d(TAG, "Syncing FCM token: $token")
                
                val fcmProfile = FcmProfileDto(id = userId, fcm_token = token)
                
                // Upsert token in fcm_profiles table
                supabase.from("fcm_profiles").upsert(fcmProfile)
                
                Log.d(TAG, "FCM token synced successfully for user $userId")
            } catch (e: Exception) {
                Log.e(TAG, "Error syncing FCM token", e)
            }
        }
    }
}
