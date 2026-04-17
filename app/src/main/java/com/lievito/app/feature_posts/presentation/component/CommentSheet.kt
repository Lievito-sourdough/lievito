package com.lievito.app.feature_posts.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.lievito.app.R
import com.lievito.app.core.util.DateUtils
import com.lievito.app.feature_posts.domain.model.Comment
import com.lievito.app.feature_posts.domain.model.User
import com.lievito.app.feature_posts.presentation.viewmodel.CommentWithReplies

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentSheet(
    comments: List<CommentWithReplies>,
    onDismissRequest: () -> Unit,
    onLikeComment: (String) -> Unit,
    onToggleReplies: (String) -> Unit,
    onReplyClick: (Comment?) -> Unit,
    onSendComment: (String) -> Unit,
    replyingTo: Comment? = null,
    isLoading: Boolean = false
) {
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight(0.85f)
                .imePadding()
                .navigationBarsPadding()
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(comments) { commentWithReplies ->
                    CommentItem(
                        comment = commentWithReplies.comment,
                        replies = commentWithReplies.replies,
                        isExpanded = commentWithReplies.isExpanded,
                        isLoadingReplies = commentWithReplies.isLoadingReplies,
                        onLikeClick = onLikeComment,
                        onReplyClick = { onReplyClick(it) },
                        onToggleReplies = onToggleReplies
                    )
                }
            }

            CommentInputArea(
                onSendClick = onSendComment,
                replyingTo = replyingTo,
                onCancelReply = { onReplyClick(null) }
            )
        }
    }
}

@Composable
fun CommentItem(
    comment: Comment,
    replies: List<Comment>,
    isExpanded: Boolean,
    isLoadingReplies: Boolean,
    onLikeClick: (String) -> Unit,
    onReplyClick: (Comment) -> Unit,
    onToggleReplies: (String) -> Unit,
    isReply: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isReply) Modifier.padding(start = 0.dp) else Modifier)
    ) {
        if (comment.author.profilePicture.isNotEmpty())
            AsyncImage(
                model = comment.author.profilePicture,
                contentDescription = null,
                modifier = Modifier
                    .size(if (isReply) 32.dp else 40.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(R.drawable.ic_account_circle)
            )
        else
            Icon(
                painter = painterResource(R.drawable.ic_account_circle),
                contentDescription = null,
                modifier = Modifier.size(if (isReply) 32.dp else 40.dp)
            )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = comment.author.displayName,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "• ${DateUtils.formatRelativeTime(comment.createdAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = comment.content,
                style = MaterialTheme.typography.bodyMedium
            )
            
            Row(
                modifier = Modifier.padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onLikeClick(comment.id) }, modifier = Modifier.size(20.dp)) {
                    val icon = if (comment.isLikedByMe) R.drawable.ic_favorite_filled
                        else R.drawable.ic_favorite_border
                    Icon(
                        painter = painterResource(icon),
                        contentDescription = "Like",
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = comment.likes.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(start = 4.dp)
                )

                if (!isReply) {
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    IconButton(onClick = { onReplyClick(comment) }, modifier = Modifier.size(20.dp)) {
                        Icon(
                            painter = painterResource(R.drawable.ic_comment),
                            contentDescription = "Reply",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = comment.repliesCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }

            if (!isReply && comment.repliesCount > 0) {
                Text(
                    text = if (isExpanded) "Hide replies" else "Show ${comment.repliesCount} replies",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .clickable { onToggleReplies(comment.id) }
                )
            }

            if (isExpanded && replies.isNotEmpty()) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    replies.forEach { reply ->
                        CommentItem(
                            comment = reply,
                            replies = emptyList(),
                            isExpanded = false,
                            isLoadingReplies = false,
                            onLikeClick = onLikeClick,
                            onReplyClick = { /* No nested replies from replies */ },
                            onToggleReplies = { },
                            isReply = true
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
            
            if (isLoadingReplies) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp).padding(top = 8.dp),
                    strokeWidth = 2.dp
                )
            }
        }
    }
}

@Composable
fun CommentInputArea(
    onSendClick: (String) -> Unit,
    replyingTo: Comment? = null,
    onCancelReply: () -> Unit
) {
    var text by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = if (replyingTo != null) "Reply to ${replyingTo.author.displayName}..." else "Add a comment...",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            leadingIcon = if (replyingTo != null) {
                {
                    IconButton(onClick = onCancelReply) {
                        Icon(
                            painter = painterResource(R.drawable.ic_cancel),
                            contentDescription = "Cancel reply",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            } else null,
            trailingIcon = {
                IconButton(
                    onClick = {
                        if (text.isNotBlank()) {
                            onSendClick(text)
                            text = ""
                        }
                    },
                    enabled = text.isNotBlank()
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_forward),
                        contentDescription = "Send",
                        tint = if (text.isNotBlank()) MaterialTheme.colorScheme.primary else Color.Gray
                    )
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CommentSheetPreview() {
    val mockUser = User("1", "bjornstjerne", "Bjørnstjerne Bjørnson", "")
    val mockComment = Comment(
        id = "1",
        content = "This is a comment, that is posted in some place on the app. Does not really matter where, now does it?",
        createdAt = "2 weeks ago",
        updatedAt = "",
        author = mockUser,
        repliesCount = 1,
        likes = 3,
        parentId = null,
        postId = "post1"
    )
    val mockReply = Comment(
        id = "2",
        content = "I approve <3",
        createdAt = "2 weeks ago",
        updatedAt = "",
        author = mockUser,
        repliesCount = 0,
        likes = 3,
        parentId = "1",
        postId = "post1",
        isLikedByMe = true
    )
    
    val comments = listOf(
        CommentWithReplies(
            comment = mockComment,
            replies = listOf(mockReply),
            isExpanded = true
        ),
        CommentWithReplies(
            comment = mockComment.copy(id = "3", content = "I like this!", repliesCount = 0),
            replies = emptyList(),
            isExpanded = false
        )
    )

    MaterialTheme {
        Surface {
            // Since ModalBottomSheet is hard to preview, we preview the content
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(comments) {
                        CommentItem(
                            comment = it.comment,
                            replies = it.replies,
                            isExpanded = it.isExpanded,
                            isLoadingReplies = false,
                            onLikeClick = {},
                            onReplyClick = {},
                            onToggleReplies = {}
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                CommentInputArea(onSendClick = {}, replyingTo = null, onCancelReply = {})
            }
        }
    }
}
