package com.lievito.app.feature_posts.data.network.source

import android.util.Log
import com.lievito.app.feature_posts.data.network.dto.*
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.filter.FilterOperation
import io.github.jan.supabase.postgrest.query.filter.FilterOperator

class PostRemoteDataSource(
    private val supabase: SupabaseClient
) {
    fun getCurrentUserId(): String? {
        return supabase.auth.currentSessionOrNull()?.user?.id
    }

    suspend fun getPosts(): List<PostDto> {
        try {
            Log.d("PostRemoteDataSource", "Fetching all posts with profiles join")
            val result = supabase
                .from("post")
                .select(columns = Columns.raw("*,author:profiles!user_id(*)"))
            
            Log.d("PostRemoteDataSource", "Raw JSON Data: ${result.data}")
            
            val list = result.decodeList<PostDto>()
            Log.d("PostRemoteDataSource", "Decoded posts count: ${list.size}")
            return list
        } catch (e: Exception) {
            Log.e("PostRemoteDataSource", "Error fetching posts", e)
            return emptyList()
        }
    }

    suspend fun getPost(postId: String): PostDto {
        try {
            val result = supabase
                .from("post")
                .select(columns = Columns.raw("*,author:profiles!user_id(*)")) {
                    filter {
                        eq("id", postId)
                    }
                }
            Log.d("PostRemoteDataSource", "Raw Single Post JSON: ${result.data}")
            return result.decodeSingle<PostDto>()
        } catch (e: Exception) {
            Log.e("PostRemoteDataSource", "Error fetching post $postId", e)
            throw e
        }
    }

    suspend fun createPost(
        post: CreatePostDto
    ) {
        supabase
            .from("post")
            .insert(post)
    }

    suspend fun getComments(
        postId: String
    ): List<CommentDto> {
        try {
            val result = supabase
                .from("post_comments")
                .select(columns = Columns.raw("*,author:profiles!user_id(*)")) {
                    filter {
                        eq("post_id", postId)
                        filter("parent_comment_id", FilterOperator.IS,  null)
                    }
                }
            Log.d("PostRemoteDataSource", "Raw Comments JSON: ${result.data}")
            return result.decodeList<CommentDto>()
        } catch (e: Exception) {
            Log.e("PostRemoteDataSource", "Error fetching comments for $postId", e)
            return emptyList()
        }
    }

    suspend fun createComment(
        comment: CreateCommentDto
    ) {
        supabase
            .from("post_comments")
            .insert(comment)
    }

    suspend fun getReplies(
        commentId: String
    ): List<CommentDto> {
        try {
            val result = supabase
                .from("post_comments")
                .select(columns = Columns.raw("*,author:profiles!user_id(*)")) {
                    filter {
                        eq("parent_comment_id", commentId)
                    }
                }
            Log.d("PostRemoteDataSource", "Raw Replies JSON: ${result.data}")
            return result.decodeList<CommentDto>()
        } catch (e: Exception) {
            Log.e("PostRemoteDataSource", "Error fetching replies for $commentId", e)
            return emptyList()
        }
    }

    suspend fun createReply(
        reply: CreateCommentDto
    ) {
        supabase
            .from("post_comments")
            .insert(reply)
    }

    suspend fun likePost(
        postId: String,
        userId: String
    ) {
        try {
            val result = supabase
                .from("post_likes")
                .insert(
                    LikePostDto(
                        postId = postId,
                        userId = userId
                    )
                )
            Log.d("PostRemoteDataSource", "Like Post Result: $result")
        } catch (e: Exception) {
            Log.e("PostRemoteDataSource", "Error liking post $postId", e)
        }
    }
    suspend fun likeComment(
        commentId: String,
        userId: String
    ) {
        try {
            val result = supabase
                .from("comment_likes")
                .insert(
                    LikeCommentDto(
                        commentId = commentId,
                        userId = userId
                    )
                )
            Log.d("PostRemoteDataSource", "Like Comment Result: $result")
        } catch (e: Exception) {
            Log.e("PostRemoteDataSource", "Error liking comment $commentId", e)
        }
    }
}
