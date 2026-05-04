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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.lievito.app.R
import com.lievito.app.core.presentation.theme.LievitoTheme
import com.lievito.app.feature_posts.domain.model.Post
import com.lievito.app.feature_posts.domain.model.User
import com.lievito.app.feature_posts.presentation.component.CommentSheet
import com.lievito.app.feature_posts.presentation.component.SocialPost
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.ui.platform.testTag
import com.lievito.app.feature_posts.domain.model.Comment
import com.lievito.app.feature_posts.presentation.viewmodel.PostSortOrder
import com.lievito.app.feature_posts.presentation.viewmodel.PostUiState
import com.lievito.app.feature_posts.presentation.viewmodel.PostViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostScreen(
    viewModel: PostViewModel = hiltViewModel(),
    onNewPostClick: () -> Unit,
    onEditPostClick: (postId: String) -> Unit,
    refreshTrigger: Boolean = false,
    onRefreshHandled: () -> Unit = {},
    onAuthorClick: (userId: String) -> Unit,
    initialPostId: String? = null
) {
    val uiState by viewModel.uiState.collectAsState()
    val pullToRefreshState = rememberPullToRefreshState()

    LaunchedEffect(refreshTrigger) {
        if (refreshTrigger) {
            viewModel.fetchPosts()
            onRefreshHandled()
        }
    }

    LaunchedEffect(initialPostId, uiState.posts) {
        if (initialPostId != null && uiState.posts.isNotEmpty()) {
            val post = uiState.posts.find { it.id == initialPostId }
            if (post != null && uiState.selectedPost?.id != initialPostId) {
                viewModel.selectPost(post)
            }
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNewPostClick,
                modifier = Modifier.offset(y = 24.dp)
            ) {
                Icon(
                    painterResource(R.drawable.ic_add),
                    contentDescription = "Add post"
                )
            }
        }
    ) { _ ->
        PullToRefreshBox(
            isRefreshing = uiState.isLoading,
            onRefresh = {
                viewModel.fetchPosts()
            },
            state = pullToRefreshState,
            modifier = Modifier.fillMaxSize()
        ) {
            PostScreenContent(
                uiState = uiState,
                onLikePost = viewModel::toggleLikePost,
                onCommentClick = viewModel::selectPost,
                onDismissComments = { viewModel.selectPost(null) },
                onLikeComment = viewModel::likeComment,
                onToggleReplies = viewModel::toggleReplies,
                onReplyClick = viewModel::setReplyingTo,
                onEditComment = viewModel::setEditingComment,
                onDeleteComment = viewModel::deleteComment,
                onSendComment = viewModel::submitCommentOrReply,
                onSortOrderChange = viewModel::onSortOrderChange,
                onEditPostClick = onEditPostClick,
                onAuthorClick = onAuthorClick
            )
        }
    }
}

@Composable
fun PostScreenContent(
    uiState: PostUiState,
    onLikePost: (String) -> Unit,
    onCommentClick: (Post) -> Unit,
    onDismissComments: () -> Unit,
    onLikeComment: (String) -> Unit,
    onToggleReplies: (String) -> Unit,
    onReplyClick: (Comment?) -> Unit,
    onEditComment: (Comment?) -> Unit,
    onDeleteComment: (String) -> Unit,
    onSendComment: (String) -> Unit,
    onSortOrderChange: (PostSortOrder) -> Unit = {},
    onEditPostClick: (postId: String) -> Unit = {},
    onAuthorClick: (userId: String) -> Unit = {},
) {
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("post_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 0.dp)
        ) {
            item {
                // Filter chips/labels as seen in Figma
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 8.dp, top = 0.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = uiState.sortOrder == PostSortOrder.NEWEST,
                        onClick = { onSortOrderChange(PostSortOrder.NEWEST) },
                        label = { Text("Newest") },
                    )
                    FilterChip(
                        selected = uiState.sortOrder == PostSortOrder.POPULAR,
                        onClick = { onSortOrderChange(PostSortOrder.POPULAR) },
                        label = { Text("Popular") },
                    )
                }
            }

            items(uiState.posts) { post ->
                val isOwnPost = post.author.userId == uiState.currentUserId
                SocialPost(
                    post = post,
                    onLikeClick = { onLikePost(post.id) },
                    onCommentClick = { onCommentClick(post) },
                    onEditClick = if (isOwnPost) {
                        { onEditPostClick(post.id) }
                    } else null,
                    onAuthorClick = { onAuthorClick(post.author.userId) }
                )
                Spacer(modifier = Modifier.height(16.dp))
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
                currentUserId = uiState.currentUserId,
                onDismissRequest = onDismissComments,
                onLikeComment = onLikeComment,
                onToggleReplies = onToggleReplies,
                onReplyClick = onReplyClick,
                onEditComment = onEditComment,
                onDeleteComment = onDeleteComment,
                onSendComment = onSendComment,
                replyingTo = uiState.replyingTo,
                editingComment = uiState.editingComment,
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
        title = "My tenth attempt at a sourdough! Whap happens for long titless <3",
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
            onEditComment = {},
            onDeleteComment = {},
            onSendComment = {}
        )
    }
}
