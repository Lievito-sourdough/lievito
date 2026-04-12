package com.lievito.app.feature_posts.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lievito.app.R
import com.lievito.app.core.presentation.theme.LievitoTheme
import com.lievito.app.feature_posts.domain.model.Post
import com.lievito.app.feature_posts.domain.model.User
import com.lievito.app.feature_posts.presentation.component.CommentSheet
import com.lievito.app.feature_posts.presentation.component.SocialPost
import com.lievito.app.feature_posts.presentation.viewmodel.PostUiState
import com.lievito.app.feature_posts.presentation.viewmodel.PostViewModel

@Composable
fun PostScreen(
    viewModel: PostViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    PostScreenContent(
        uiState = uiState,
        onLikePost = viewModel::likePost,
        onCommentClick = viewModel::selectPost,
        onDismissComments = { viewModel.selectPost(null) },
        onLikeComment = viewModel::likeComment,
        onToggleReplies = viewModel::toggleReplies,
        onReplyClick = viewModel::setReplyingTo,
        onSendComment = viewModel::submitCommentOrReply
    )
}

@Composable
fun PostScreenContent(
    uiState: PostUiState,
    onLikePost: (String) -> Unit,
    onCommentClick: (Post) -> Unit,
    onDismissComments: () -> Unit,
    onLikeComment: (String) -> Unit,
    onToggleReplies: (String) -> Unit,
    onReplyClick: (com.lievito.app.feature_posts.domain.model.Comment?) -> Unit,
    onSendComment: (String) -> Unit
) {
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = { Icon(painterResource(R.drawable.ic_edit), "Feed") },
                    label = { Text("Feed") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { },
                    icon = { Icon(painterResource(R.drawable.ic_visibility), "Recipes") },
                    label = { Text("Recipes") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { },
                    icon = { Icon(painterResource(R.drawable.ic_chevron_forward), "Starters") },
                    label = { Text("Starters") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { },
                    icon = { Icon(painterResource(R.drawable.ic_account_circle), "Profile") },
                    label = { Text("Profile") }
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { /* TODO */ }) {
                Text("+", style = MaterialTheme.typography.headlineSmall)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            item {
                // Filter chips/labels as seen in Figma
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = true,
                        onClick = {},
                        label = { Text("Newest") },
                        leadingIcon = { Text("✓") }
                    )
                    FilterChip(
                        selected = false,
                        enabled = false,
                        onClick = {},
                        label = { Text("Popular") }
                    )
                    FilterChip(
                        selected = false,
                        onClick = {},
                        label = { Text("Follows") },
                        leadingIcon = { Text("✓") }
                    )
                }
            }

            items(uiState.posts) { post ->
                SocialPost(
                    post = post,
                    onLikeClick = { onLikePost(post.id) },
                    onCommentClick = { onCommentClick(post) }
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            }
            item {
                Spacer(
                    modifier = Modifier
                        .height(128.dp)
                )
            }
        }

        if (uiState.selectedPost != null) {
            CommentSheet(
                comments = uiState.comments,
                onDismissRequest = onDismissComments,
                onLikeComment = onLikeComment,
                onToggleReplies = onToggleReplies,
                onReplyClick = onReplyClick,
                onSendComment = onSendComment,
                replyingTo = uiState.replyingTo,
                isLoading = uiState.isCommentsLoading
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PostScreenPreview() {
    val mockUser = User("1", "morten", "Morten Andreas Myrstad", "")
    val mockPost = Post(
        id = "1",
        title = "My tenth attemt at a sourdough! <3",
        content = "For the third time i have finally gotten a good sourdough and just had to share you know? This is a huge step for me and a huge step for sourdough kind....",
        createdAt = "2 weeks ago",
        updatedAt = "",
        author = mockUser,
        commentsCount = 8,
        likesCount = 44,
        images = listOf("", "", "")
    )

    LievitoTheme {
        PostScreenContent(
            uiState = PostUiState(posts = listOf(mockPost, mockPost)),
            onLikePost = {},
            onCommentClick = {},
            onDismissComments = {},
            onLikeComment = {},
            onToggleReplies = {},
            onReplyClick = {},
            onSendComment = {}
        )
    }
}
