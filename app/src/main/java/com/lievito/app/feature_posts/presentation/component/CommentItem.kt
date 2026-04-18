package com.lievito.app.feature_posts.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import androidx.compose.ui.tooling.preview.Preview
import com.lievito.app.feature_posts.domain.model.User
import com.lievito.app.R
import com.lievito.app.core.util.DateUtils
import com.lievito.app.feature_posts.domain.model.Comment

@Composable
fun CommentItem(
    comment: Comment,
    replies: List<Comment>,
    isExpanded: Boolean,
    isLoadingReplies: Boolean,
    currentUserId: String?,
    onLikeClick: (String) -> Unit,
    onReplyClick: (Comment) -> Unit,
    onEditClick: (Comment) -> Unit,
    onDeleteClick: (String) -> Unit,
    onToggleReplies: (String) -> Unit,
    isReply: Boolean = false
) {
    var showOptions by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isReply) Modifier.padding(start = 0.dp) else Modifier)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 4.dp, vertical = 8.dp)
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

                if (comment.author.userId == currentUserId) {
                    Spacer(modifier = Modifier.weight(1f))
                    Box {
                        IconButton(
                            onClick = { showOptions = true },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_more_vertical),
                                contentDescription = "Options",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = showOptions,
                            onDismissRequest = { showOptions = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Edit") },
                                onClick = {
                                    showOptions = false
                                    onEditClick(comment)
                                },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_edit),
                                        contentDescription = "Edit",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                                onClick = {
                                    showOptions = false
                                    onDeleteClick(comment.id)
                                },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_delete),
                                        contentDescription = "Delete comment",
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            )
                        }
                    }
                }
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

            if (isExpanded && replies.isNotEmpty()) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    replies.forEach { reply ->
                        CommentItem(
                            comment = reply,
                            replies = emptyList(),
                            isExpanded = false,
                            isLoadingReplies = false,
                            currentUserId = currentUserId,
                            onLikeClick = onLikeClick,
                            onReplyClick = { _ -> /* No nested replies from replies */ },
                            onEditClick = onEditClick,
                            onDeleteClick = onDeleteClick,
                            onToggleReplies = { _ -> },
                            isReply = true
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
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

            if (isLoadingReplies) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp).padding(top = 8.dp),
                    strokeWidth = 2.dp
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CommentItemPreview() {
    val mockUser = User("1", "morten", "Morten Andreas Myrstad", "")
    val mockComment = Comment(
        id = "1",
        content = "This is a comment on a post!",
        createdAt = "2 weeks ago",
        updatedAt = "",
        author = mockUser,
        repliesCount = 2,
        likes = 12,
        parentId = null,
        postId = "post1"
    )

    MaterialTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            CommentItem(
                comment = mockComment,
                replies = emptyList(),
                isExpanded = false,
                isLoadingReplies = false,
                currentUserId = "1",
                onLikeClick = {},
                onReplyClick = {},
                onEditClick = {},
                onDeleteClick = {},
                onToggleReplies = {}
            )
        }
    }
}