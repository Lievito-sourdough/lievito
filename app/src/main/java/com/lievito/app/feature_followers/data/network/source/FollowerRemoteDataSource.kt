package com.lievito.app.feature_followers.data.network.source

import android.util.Log
import com.lievito.app.feature_followers.data.network.dto.CreateFollowDto
import com.lievito.app.feature_followers.data.network.dto.FollowDto
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from

class FollowerRemoteDataSource(
    private val supabase: SupabaseClient
) {
    fun getCurrentUserId(): String? {
        return supabase.auth.currentSessionOrNull()?.user?.id
    }

    suspend fun getFollow(following: String, follower: String): FollowDto {
        try {
            val result = supabase
                .from("profile_follower")
                .select {
                    filter {
                        eq("following", following)
                        eq("follower", follower)
                    }
                }.decodeSingle<FollowDto>()
            return result
        }
        catch (e: Exception) {
            throw e

        }
    }

    suspend fun isFollowing(user: String): Boolean {
        val userId = getCurrentUserId() ?: ""
        if (userId.isEmpty()) {
            Log.e("FollowerRemoteDataSource", "Auth user not found")
            return false
        }

        try {
            val result = supabase
                .from("profile_follower")
                .select {
                    filter {
                        eq("follower", userId)
                        eq("following", user)
                    }
                }.decodeList<FollowDto>()
            return result.isNotEmpty()
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun getFollowedIds(followingIds: List<String>): List<String> {
        val userId = getCurrentUserId() ?: return emptyList()
        try {
            val result = supabase
                .from("profile_follower")
                .select {
                    filter {
                        eq("follower", userId)
                        isIn("following", followingIds)
                    }
                }.decodeList<FollowDto>()
            return result.mapNotNull { it.following }
        } catch (e: Exception) {
            Log.e("FollowerRemoteDataSource", "Error checking followed IDs", e)
            return emptyList()
        }
    }

    suspend fun getAllFollowing(): List<FollowDto> {
        val userId = getCurrentUserId() ?: ""
        if (userId.isEmpty()) {
            Log.e("FollowerRemoteDataSource", "Auth user not found")
            return emptyList()
        }
        try {
            val result = supabase
                .from("profile_follower")
                .select(columns = io.github.jan.supabase.postgrest.query.Columns.raw("*,following_user:profiles!following(*)")) {
                    filter {
                        eq("follower", userId)
                    }
                }.decodeList<FollowDto>()
            return result
        } catch (e: Exception) {
            Log.e("FollowerRemoteDataSource", "Error fetching following", e)
            throw e
        }
    }

    suspend fun follow(follow: String) {
        val userId = getCurrentUserId() ?: "";
        if (userId.isEmpty()) {
            Log.e("FollowerRemoteDataSource", "Auth user not found");
            return
        }

        try {
            supabase
                .from("profile_follower")
                .insert(
                    CreateFollowDto(
                        following = follow,
                        follower = userId,
                    )
                )
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun unfollow(unfollow: String) {
        val userId = getCurrentUserId() ?: "";
        if (userId.isEmpty()) {
            Log.e("FollowerRemoteDataSource", "Auth user not found");
            return
        }

        try {
            supabase
                .from("profile_follower")
                .delete {
                    filter {
                        eq("following", unfollow)
                        eq("follower", userId)
                    }
                }
        } catch (e: Exception) {
            throw e
        }
    }
}