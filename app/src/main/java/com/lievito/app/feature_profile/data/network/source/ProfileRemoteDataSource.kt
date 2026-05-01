package com.lievito.app.feature_profile.data.network.source

import android.util.Log
import com.lievito.app.feature_profile.data.network.dto.DetailedProfileDto
import com.lievito.app.feature_profile.data.network.dto.ProfileDetailsDto
import com.lievito.app.feature_profile.data.network.dto.UpdateProfileDto
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns

class ProfileRemoteDataSource(
    private val supabase: SupabaseClient
) {
    fun getCurrentUserId(): String? {
        return supabase.auth.currentSessionOrNull()?.user?.id
    }

    suspend fun getProfile(userId: String, isRetry: Boolean = false): DetailedProfileDto {
        return try {
            val result = supabase.from("profiles")
                .select(columns = Columns.raw("*, profile_details(*)")) {
                    filter {
                        eq("user_id", userId)
                    }
                }
            val profile = result.decodeSingle<DetailedProfileDto>()
            
            // If profile details are missing (e.g. legacy user), initialize them
            if (profile.details == null && !isRetry) {
                Log.d("ProfileRemoteDataSource", "Profile details missing for $userId, initializing...")
                initializeProfileDetails(userId)
                // Re-fetch once to get the initialized details
                return getProfile(userId, isRetry = true)
            }
            
            profile
        } catch (e: Exception) {
            Log.e("ProfileRemoteDataSource", "Error fetching profile for $userId", e)
            throw e
        }
    }

    private suspend fun initializeProfileDetails(userId: String) {
        try {
            val details = ProfileDetailsDto(
                userId = userId
            )
            supabase.from("profile_details").insert(details)
        } catch (e: Exception) {
            Log.e("ProfileRemoteDataSource", "Error initializing profile details for $userId", e)
        }
    }

    suspend fun updateProfile(update: UpdateProfileDto) {
        try {
            supabase.from("profile_details").upsert(update)
        } catch (e: Exception) {
            Log.e("ProfileRemoteDataSource", "Error updating profile", e)
            throw e
        }
    }

    suspend fun searchProfiles(query: String): List<DetailedProfileDto> {
        return try {
            supabase.from("profiles")
                .select(columns = Columns.raw("*, profile_details(*)")) {
                    filter {
                        or {
                            ilike("username", "%$query%")
                            ilike("display_name", "%$query%")
                        }
                    }
                }.decodeList<DetailedProfileDto>()
        } catch (e: Exception) {
            Log.e("ProfileRemoteDataSource", "Error searching profiles for $query", e)
            return emptyList()
        }
    }
}
