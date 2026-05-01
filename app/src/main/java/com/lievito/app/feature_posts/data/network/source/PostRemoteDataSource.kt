package com.lievito.app.feature_posts.data.network.source

import android.util.Log
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import java.io.ByteArrayOutputStream
import java.io.InputStream
import com.lievito.app.feature_posts.data.mapper.toDomain
import com.lievito.app.feature_posts.data.network.dto.*
import com.lievito.app.feature_posts.domain.model.Comment
import com.lievito.app.feature_posts.domain.model.Post
import androidx.exifinterface.media.ExifInterface
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.filter.FilterOperator
import kotlin.collections.emptySet

import io.github.jan.supabase.storage.storage
import java.util.UUID

class PostRemoteDataSource(
    private val supabase: SupabaseClient
) {
    fun getCurrentUserId(): String? {
        return supabase.auth.currentSessionOrNull()?.user?.id
    }

    suspend fun uploadImage(
        postId: String,
        imageId: String,
        byteArray: ByteArray
    ): String {
        try {
            val webpData = convertToWebp(byteArray)
            val bucket = supabase.storage.from("post-images")
            val path = "$postId/$imageId.webp"
            bucket.upload(path, webpData) {
                upsert = true
            }
            return bucket.publicUrl(path)
        } catch (e: Exception) {
            Log.e("PostRemoteDataSource", "Error uploading image", e)
            throw e
        }
    }

    private fun convertToWebp(byteArray: ByteArray): ByteArray {
        val bitmap = BitmapFactory.decodeByteArray(byteArray, 0, byteArray.size) ?: return byteArray
        val rotatedBitmap = rotateByExif(bitmap, byteArray)
        val bitmapToUse = if (rotatedBitmap != bitmap) {
            bitmap.recycle()
            rotatedBitmap
        } else {
            rotatedBitmap
        }
        val outputStream = ByteArrayOutputStream()
        @Suppress("DEPRECATION")
        val format = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            Bitmap.CompressFormat.WEBP_LOSSY
        } else {
            Bitmap.CompressFormat.WEBP
        }
        bitmapToUse.compress(format, 80, outputStream)
        if (bitmapToUse != bitmap) {
            bitmapToUse.recycle()
        }
        return outputStream.toByteArray()
    }

    private fun rotateByExif(bitmap: Bitmap, byteArray: ByteArray): Bitmap {
        return try {
            val inputStream: InputStream = byteArray.inputStream()
            val exif = ExifInterface(inputStream)
            inputStream.close()

            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )

            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
                else -> return bitmap
            }

            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } catch (e: Exception) {
            Log.e("PostRemoteDataSource", "Failed to rotate by EXIF: ${e.message}")
            bitmap
        }
    }

    suspend fun getPosts(): List<Post> {
        return getPostsByFilter(null)
    }

    suspend fun getPostsByUser(userId: String): List<Post> {
        return getPostsByFilter(userId)
    }

    private suspend fun getPostsByFilter(userId: String?): List<Post> {
        try {
            val result = supabase
                .from("post")
                .select(columns = Columns.raw("*,author:profiles!user_id(*)")) {
                    if (userId != null) {
                        filter {
                            eq("user_id", userId)
                        }
                    }
                }

            val posts = result.decodeList<PostDto>()
            if (posts.isEmpty()) return emptyList()

            val currentUserId = getCurrentUserId()
            val likedPostIds = if(currentUserId != null) {
                val postIds = posts.map { it.id } as List<String>
                supabase.from("post_likes")
                    .select {
                        filter {
                            eq("user_id", currentUserId)
                            isIn("post_id", postIds)
                        }
                    }.decodeList<LikePostDto>().map { it.postId }.toSet()
            } else {
                emptySet()
            }

            return posts.map { it.toDomain().copy(isLikedByMe = likedPostIds.contains(it.id)) }
        } catch (e: Exception) {
            Log.e("PostRemoteDataSource", "Error fetching posts", e)
            return emptyList()
        }
    }

    suspend fun getPost(postId: String): Post {
        try {
            val result = supabase
                .from("post")
                .select(columns = Columns.raw("*,author:profiles!user_id(*)")) {
                    filter {
                        eq("id", postId)
                    }
                }.decodeSingle<PostDto>()

            val userId = getCurrentUserId() ?: return PostDto().toDomain()

            val isLiked = if(userId.isEmpty()) {
                val likeCheck = supabase.from("post_likes")
                    .select {
                        filter {
                            eq("post_id", postId)
                            eq("user_id", userId)
                        }
                    }
                likeCheck.decodeList<LikePostDto>().isNotEmpty()
            } else {
                false
            }

            return result.toDomain().copy(isLikedByMe = isLiked)
        } catch (e: Exception) {
            Log.e("PostRemoteDataSource", "Error fetching post $postId", e)
            throw e
        }
    }

    suspend fun upsertPost(
        post: CreatePostDto,
        newImages: List<ByteArray> = emptyList()
    ): String {
        Log.d("PostRemoteDataSource", "upsertPost called with ${newImages.size} new images. Post ID: ${post.id}")
        val postId = post.id ?: UUID.randomUUID().toString()

        val uploadedUrls = newImages.map { data ->
            val imageId = UUID.randomUUID().toString()
            Log.d("PostRemoteDataSource", "Uploading image $imageId for post $postId")
            val url = uploadImage(postId, imageId, data)
            Log.d("PostRemoteDataSource", "Uploaded image URL: $url")
            url
        }

        // Filter out local URIs from media and add the newly uploaded URLs
        val existingMedia = post.media?.filter { it.startsWith("http") } ?: emptyList()
        val finalMedia = existingMedia + uploadedUrls
        Log.d("PostRemoteDataSource", "Final media list size: ${finalMedia.size}")

        val postToUpsert = post.copy(
            id = postId,
            media = if (finalMedia.isEmpty()) null else finalMedia
        )

        try {
            supabase.from("post").upsert(postToUpsert)
            Log.d("PostRemoteDataSource", "Post upserted successfully")
        } catch (e: Exception) {
            Log.e("PostRemoteDataSource", "Error upserting post", e)
            throw e
        }
        return postId
    }

    suspend fun deletePost(
        postId: String
    ) {
        try {
            Log.d("PostRemoteDataSource", "Deleting post with id: $postId")
            val result = supabase
                .from("post")
                .delete {
                    filter {
                        eq("id", postId)
                    }
                }
            Log.d("PostRemoteDataSource", "Delete Post Result: $result")
        } catch (e: Exception) {
            Log.e("PostRemoteDataSource", "Error deleting post $postId", e)
            throw e
        }
    }

    suspend fun getComments(
        postId: String
    ): List<Comment> {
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
            val comments = result.decodeList<CommentDto>()
            if (comments.isEmpty()) return emptyList()

            val userId = getCurrentUserId()
            val likedCommentIds = if (userId != null) {
                val commentIds = comments.map { it.id } as List<String>
                supabase.from("comment_likes")
                    .select {
                        filter {
                            eq("user_id", userId)
                            isIn("comment_id", commentIds)
                        }
                    }.decodeList<LikeCommentDto>().map { it.commentId }.toSet()
            } else {
                emptySet()
            }

            return comments.map { it.toDomain().copy(isLikedByMe = likedCommentIds.contains(it.id)) }
        } catch (e: Exception) {
            Log.e("PostRemoteDataSource", "Error fetching comments for $postId", e)
            return emptyList()
        }
    }

    suspend fun upsertComment(
        comment: CreateCommentDto
    ) {
        supabase
            .from("post_comments")
            .upsert(comment)
    }

    suspend fun getReplies(
        commentId: String
    ): List<Comment> {
        try {
            val result = supabase
                .from("post_comments")
                .select(columns = Columns.raw("*,author:profiles!user_id(*)")) {
                    filter {
                        eq("parent_comment_id", commentId)
                    }
                }
            val replies = result.decodeList<CommentDto>()
            if (replies.isEmpty()) return emptyList()

            val userId = getCurrentUserId()
            val likedReplyIds = if (userId != null) {
                val replyIds = replies.map { it.id } as List<String>
                supabase.from("comment_likes")
                    .select {
                        filter {
                            eq("user_id", userId)
                            isIn("comment_id", replyIds)
                        }
                    }.decodeList<LikeCommentDto>().map { it.commentId }.toSet()
            } else {
                emptySet()
            }

            return replies.map { it.toDomain().copy(isLikedByMe = likedReplyIds.contains(it.id)) }
        } catch (e: Exception) {
            Log.e("PostRemoteDataSource", "Error fetching replies for $commentId", e)
            return emptyList()
        }
    }

    suspend fun upsertReply(
        reply: CreateCommentDto
    ) {
        supabase
            .from("post_comments")
            .upsert(reply)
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

    suspend fun unlikePost(
        postId: String,
        userId: String
    ) {
        try {
            val result = supabase
                .from("post_likes")
                .delete {
                    filter {
                        eq("post_id", postId)
                        eq("user_id", userId)
                    }
                }
            Log.d("PostRemoteDataSource", "Unlike Post Result: $result")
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

    suspend fun unlikeComment(
        commentId: String,
        userId: String
    ) {
        try {
            val result = supabase
                .from("comment_likes")
                .delete {
                    filter {
                        eq("comment_id", commentId)
                        eq("user_id", userId)
                    }
                }
            Log.d("PostRemoteDataSource", "Unlike Comment Result: $result")
        } catch (e: Exception) {
            Log.e("PostRemoteDataSource", "Error unliking comment $commentId", e)
        }
    }

    suspend fun deleteComment(commentId: String) {
        try {
            supabase.from("post_comments").delete {
                filter {
                    eq("id", commentId)
                }
            }
        } catch (e: Exception) {
            Log.e("PostRemoteDataSource", "Error deleting comment $commentId", e)
            throw e
        }
    }
}
