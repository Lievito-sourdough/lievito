package com.lievito.app.feature_posts.presentation.screen

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.lievito.app.feature_posts.domain.model.Comment
import com.lievito.app.feature_posts.presentation.viewmodel.PostTestViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostTestScreen(
    onNavigateBack: () -> Unit,
    viewModel: PostTestViewModel = hiltViewModel()
) {
    val state by viewModel.state
    var showCommentsSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Post Use Case Test") },
                navigationIcon = {
                    TextButton(onClick = onNavigateBack) {
                        Text("Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }

            state.error?.let { error ->
                Log.e("PostTestScreen", "Error: $error")
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center).padding(16.dp)
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.posts) { post ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = post.title, style = MaterialTheme.typography.titleMedium)
                            Text(text = "By: ${post.author.displayName} (@${post.author.username})", style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = post.content, style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "Likes: ${post.likesCount}", style = MaterialTheme.typography.labelSmall)
                                    TextButton(onClick = { viewModel.likePost(post.id) }) {
                                        Text("Like")
                                    }
                                }
                                TextButton(onClick = {
                                    viewModel.fetchComments(post.id)
                                    showCommentsSheet = true
                                }) {
                                    Text(text = "Comments: ${post.commentsCount}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            for ( image in post.images ) {
                                AsyncImage(
                                    model = image,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxWidth().height(200.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCommentsSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showCommentsSheet = false
                viewModel.clearReplies()
            }
        ) {
            CommentsSheetContent(
                comments = state.comments,
                isLoading = state.isCommentsLoading,
                replies = state.replies,
                selectedCommentId = state.selectedCommentId,
                onReplyClick = { viewModel.fetchReplies(it) },
                onAddComment = { content ->
                    state.selectedPostId?.let { viewModel.createComment(it, content) }
                },
                onAddReply = { commentId, content ->
                    // Assuming we need postId for createReply as well based on repository impl
                    // But ViewModel only takes commentId and content.
                    // Let's check CreateReplyUseCase again.
                    viewModel.createReply(commentId, content)
                },
                onLikeComment = { viewModel.likeComment(it) }
            )
        }
    }
}

@Composable
fun CommentsSheetContent(
    comments: List<Comment>,
    isLoading: Boolean,
    replies: List<Comment>,
    selectedCommentId: String?,
    onReplyClick: (String) -> Unit,
    onAddComment: (String) -> Unit,
    onAddReply: (String, String) -> Unit,
    onLikeComment: (String) -> Unit
) {
    var newCommentText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.8f)
            .padding(16.dp)
    ) {
        Text(text = "Comments", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = newCommentText,
                onValueChange = { newCommentText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Add a comment...") }
            )
            Button(
                onClick = {
                    if (newCommentText.isNotBlank()) {
                        onAddComment(newCommentText)
                        newCommentText = ""
                    }
                },
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text("Post")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(comments) { comment ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "${comment.author.displayName} (@${comment.author.username})",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(text = comment.content, style = MaterialTheme.typography.bodyMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Likes: ${comment.likes}",
                                style = MaterialTheme.typography.labelSmall
                            )
                            TextButton(onClick = { onLikeComment(comment.id) }) {
                                Text("Like", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        TextButton(onClick = { onReplyClick(comment.id) }) {
                            Text(
                                text = "Replies: ${comment.repliesCount}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    if (selectedCommentId == comment.id) {
                        RepliesList(
                            replies = replies,
                            onAddReply = { onAddReply(comment.id, it) },
                            onLikeReply = { onLikeComment(it) }
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(top = 8.dp), thickness = 0.5.dp)
                }
            }
        }
    }
}

@Composable
fun RepliesList(
    replies: List<Comment>,
    onAddReply: (String) -> Unit,
    onLikeReply: (String) -> Unit
) {
    var newReplyText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .padding(start = 24.dp, top = 8.dp)
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = newReplyText,
                onValueChange = { newReplyText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Add a reply...") },
                textStyle = MaterialTheme.typography.bodySmall
            )
            Button(
                onClick = {
                    if (newReplyText.isNotBlank()) {
                        onAddReply(newReplyText)
                        newReplyText = ""
                    }
                },
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text("Reply", style = MaterialTheme.typography.labelSmall)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (replies.isEmpty()) {
            Text(text = "No replies yet", style = MaterialTheme.typography.bodySmall)
        }
        replies.forEach { reply ->
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                Text(
                    text = "${reply.author.displayName} (@${reply.author.username})",
                    style = MaterialTheme.typography.labelSmall
                )
                Text(text = reply.content, style = MaterialTheme.typography.bodySmall)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Likes: ${reply.likes}", style = MaterialTheme.typography.labelSmall)
                    TextButton(onClick = { onLikeReply(reply.id) }) {
                        Text("Like", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
