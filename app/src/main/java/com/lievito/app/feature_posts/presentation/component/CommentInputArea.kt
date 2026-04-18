package com.lievito.app.feature_posts.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.lievito.app.feature_posts.domain.model.User
import com.lievito.app.R
import com.lievito.app.feature_posts.domain.model.Comment

@Composable
fun CommentInputArea(
    onSendClick: (String) -> Unit,
    replyingTo: Comment? = null,
    editingComment: Comment? = null,
    onCancelReply: () -> Unit,
    onCancelEdit: () -> Unit
) {
    var text by remember { mutableStateOf("") }

    LaunchedEffect(editingComment) {
        if (editingComment != null) {
            text = editingComment.content
        } else {
            text = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        if (editingComment != null || replyingTo != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_cancel),
                    contentDescription = "Cancel",
                    modifier = Modifier.size(16.dp).clickable {
                        if (editingComment != null) onCancelEdit() else onCancelReply()
                    },
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (editingComment != null) "Editing comment" else "Replying to ${replyingTo?.author?.displayName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text(
                        text = when {
                            editingComment != null -> "Edit comment..."
                            replyingTo != null -> "Write a reply..."
                            else -> "Add a comment..."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    if (text.isNotBlank()) {
                        onSendClick(text)
                        text = ""
                    }
                },
                enabled = text.isNotBlank(),
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = if (text.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        shape = CircleShape
                    ),
                colors = IconButtonDefaults.iconButtonColors(
                    contentColor = if (text.isNotBlank()) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_send),
                    contentDescription = "Send",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CommentInputAreaPreview() {
    MaterialTheme {
        CommentInputArea(
            onSendClick = {},
            onCancelReply = {},
            onCancelEdit = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CommentInputAreaReplyingPreview() {
    val mockUser = User("1", "morten", "Morten Andreas Myrstad", "")
    val mockComment = Comment(
        id = "1",
        content = "My tenth attempt at a sourdough!",
        createdAt = "2 weeks ago",
        updatedAt = "",
        author = mockUser,
        repliesCount = 0,
        likes = 0,
        parentId = null,
        postId = "post1"
    )

    MaterialTheme {
        CommentInputArea(
            onSendClick = {},
            replyingTo = mockComment,
            onCancelReply = {},
            onCancelEdit = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CommentInputAreaEditingPreview() {
    val mockUser = User("1", "morten", "Morten Andreas Myrstad", "")
    val mockComment = Comment(
        id = "1",
        content = "This is what I am currently editing",
        createdAt = "2 weeks ago",
        updatedAt = "",
        author = mockUser,
        repliesCount = 0,
        likes = 0,
        parentId = null,
        postId = "post1"
    )

    MaterialTheme {
        CommentInputArea(
            onSendClick = {},
            editingComment = mockComment,
            onCancelReply = {},
            onCancelEdit = {}
        )
    }
}