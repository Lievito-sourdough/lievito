package com.lievito.app.feature_posts.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lievito.app.feature_posts.domain.model.Comment
import com.lievito.app.feature_posts.domain.model.User
import com.lievito.app.feature_posts.presentation.viewmodel.CommentWithReplies

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentSheet(
    comments: List<CommentWithReplies>,
    currentUserId: String?,
    onDismissRequest: () -> Unit,
    onLikeComment: (String) -> Unit,
    onToggleReplies: (String) -> Unit,
    onReplyClick: (Comment?) -> Unit,
    onEditComment: (Comment?) -> Unit,
    onDeleteComment: (String) -> Unit,
    onSendComment: (String) -> Unit,
    replyingTo: Comment? = null,
    editingComment: Comment? = null,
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
                        currentUserId = currentUserId,
                        onLikeClick = onLikeComment,
                        onReplyClick = { onReplyClick(it) },
                        onEditClick = onEditComment,
                        onDeleteClick = onDeleteComment,
                        onToggleReplies = onToggleReplies
                    )
                }
            }

            CommentInputArea(
                onSendClick = onSendComment,
                replyingTo = replyingTo,
                editingComment = editingComment,
                onCancelReply = { onReplyClick(null) },
                onCancelEdit = { onEditComment(null) }
            )
        }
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
            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 16.dp)) {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(comments) {
                        CommentItem(
                            comment = it.comment,
                            replies = it.replies,
                            isExpanded = it.isExpanded,
                            isLoadingReplies = false,
                            currentUserId = "1",
                            onLikeClick = { _ -> },
                            onReplyClick = { _ -> },
                            onEditClick = { _ -> },
                            onDeleteClick = { _ -> },
                            onToggleReplies = { _ -> }
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                CommentInputArea(
                    onSendClick = {},
                    replyingTo = null,
                    editingComment = null,
                    onCancelReply = {},
                    onCancelEdit = {}
                )
            }
        }
    }
}
