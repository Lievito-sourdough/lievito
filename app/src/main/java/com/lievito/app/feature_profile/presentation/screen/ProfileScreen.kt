package com.lievito.app.feature_profile.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lievito.app.R
import com.lievito.app.feature_posts.presentation.component.CommentSheet
import com.lievito.app.feature_posts.presentation.component.SocialPost
import com.lievito.app.feature_profile.presentation.component.DetailedProfileCard
import com.lievito.app.feature_profile.presentation.contract.ProfileEvent
import com.lievito.app.feature_profile.presentation.contract.ProfileIntent
import com.lievito.app.feature_profile.presentation.contract.ProfileTab
import com.lievito.app.feature_profile.presentation.contract.ProfileUiState
import com.lievito.app.feature_profile.presentation.viewmodel.ProfileViewModel
import com.lievito.app.feature_recipe.presentation.components.RecipeCard
import com.lievito.app.feature_recipe.presentation.components.rememberRecipeCardState
import com.lievito.app.feature_profile.domain.model.Profile
import androidx.compose.ui.tooling.preview.Preview
import com.lievito.app.feature_onboarding.presentation.viewmodels.LogoutViewModel

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    com.lievito.app.core.util.Preview {
        ProfileScreenContent(
            uiState = ProfileUiState(
                profile = Profile(
                    id = "1",
                    username = "myrstad",
                    displayName = "Morten Andreas Myrstad",
                    profilePicture = "",
                    followers = 420,
                    following = 42,
                    recipes = 7,
                    posts = 11,
                    bio = "This is my incredibly exciting BIO explaining exactly why I AM using LIEVITO...",
                    isPrivate = true
                ),
                isMyProfile = true
            ),
            onEvent = {},
            showBackButton = false
        )
    }
}

@Composable
fun ProfileScreen(
    onBackClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSearchClick: () -> Unit,
    onRecipeClick: (String) -> Unit,
    onPostClick: (String) -> Unit,
    onProfileClick: (String) -> Unit,
    onLogout: () -> Unit,
    showBackButton: Boolean = false,
    viewModel: ProfileViewModel = hiltViewModel(),
    logoutViewModel: LogoutViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.onEvent(ProfileEvent.OnRefresh)
    }

    LaunchedEffect(viewModel) {
        viewModel.intent.collect { intent ->
            when (intent) {
                is ProfileIntent.NavigateBack -> onBackClick()
                is ProfileIntent.NavigateToEditProfile -> onEditProfileClick()
                is ProfileIntent.NavigateToSettings -> onSettingsClick()
                is ProfileIntent.NavigateToSearch -> onSearchClick()
                is ProfileIntent.NavigateToRecipeDetail -> onRecipeClick(intent.recipeId)
                is ProfileIntent.NavigateToPostDetail -> onPostClick(intent.postId)
            }
        }
    }

    ProfileScreenContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onAuthorClick = onProfileClick,
        onLogoutClick = {
            logoutViewModel.logout()
            onLogout()
        },
        showBackButton = showBackButton
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreenContent(
    uiState: ProfileUiState,
    onEvent: (ProfileEvent) -> Unit,
    onAuthorClick: (String) -> Unit = {},
    onLogoutClick: () -> Unit = {},
    showBackButton: Boolean = false
) {
    Scaffold(
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0.dp),
                title = { Text("Profile") },
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(onClick = { onEvent(ProfileEvent.OnBackClick) }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_back),
                                contentDescription = "Back"
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { onEvent(ProfileEvent.OnSearchClick) }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_search),
                            contentDescription = "Search"
                        )
                    }
                    IconButton(onClick = { onEvent(ProfileEvent.OnSettingsClick) }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_settings),
                            contentDescription = "Settings"
                        )
                    }
                }
            )
        }
    ) { padding ->
        val layoutDirection = LocalLayoutDirection.current
        PullToRefreshBox(
            isRefreshing = uiState.isLoading,
            onRefresh = { onEvent(ProfileEvent.OnRefresh) },
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = padding.calculateStartPadding(layoutDirection),
                    top = padding.calculateTopPadding(),
                    end = padding.calculateEndPadding(layoutDirection),
                    bottom = 0.dp
                )
        ) {
            if (uiState.error != null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = uiState.error, color = MaterialTheme.colorScheme.error)
                }
            } else if (uiState.profile != null) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 0.dp)
                ) {
                    item {
                        DetailedProfileCard(
                            profile = uiState.profile,
                            isMyProfile = uiState.isMyProfile,
                            isFollowing = uiState.isFollowing,
                            onEditClick = { onEvent(ProfileEvent.OnEditProfileClick) },
                            onFollowClick = { onEvent(ProfileEvent.OnFollowClick) },
                            onUnfollowClick = { onEvent(ProfileEvent.OnUnfollowClick) },
                            onSettingsClick = { onEvent(ProfileEvent.OnSettingsClick) },
                            onLogoutClick = onLogoutClick,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (uiState.profile.isPrivate && !uiState.isMyProfile) {
                        item {
                            PrivateProfileView()
                        }
                    } else {
                        item {
                            ProfileTabs(
                                activeTab = uiState.activeTab,
                                onTabSelected = { onEvent(ProfileEvent.OnTabSelected(it)) }
                            )
                        }

                        when (uiState.activeTab) {
                            ProfileTab.POSTS -> {
                                if (uiState.posts.isEmpty()) {
                                    item {
                                        EmptyState(message = "No posts yet")
                                    }
                                } else {
                                    items(uiState.posts) { post ->
                                        SocialPost(
                                            post = post,
                                            onLikeClick = { onEvent(ProfileEvent.OnLikePost(post.id)) },
                                            onCommentClick = { onEvent(ProfileEvent.OnCommentClick(post.id)) },
                                            onAuthorClick = onAuthorClick,
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                            ProfileTab.RECIPES -> {
                                if (uiState.recipes.isEmpty()) {
                                    item {
                                        EmptyState(message = "No recipes yet")
                                    }
                                } else {
                                    items(uiState.recipes) { recipe ->
                                        val cardState = rememberRecipeCardState(
                                            recipe = recipe,
                                            isCurrentUserAuthor = uiState.isMyProfile,
                                            onClick = { onEvent(ProfileEvent.OnRecipeClick(recipe.id)) },
                                            onFavoriteClick = { /* TODO */ },
                                            onBakeClick = { /* TODO */ },
                                            showBakeButton = false
                                        )
                                        RecipeCard(
                                            state = cardState,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (uiState.selectedPost != null) {
                    CommentSheet(
                        comments = uiState.comments,
                        currentUserId = uiState.currentUserId,
                        onDismissRequest = { onEvent(ProfileEvent.OnDismissComments()) },
                        onLikeComment = { onEvent(ProfileEvent.OnLikeComment(it)) },
                        onToggleReplies = { onEvent(ProfileEvent.OnToggleReplies(it)) },
                        onReplyClick = { onEvent(ProfileEvent.OnReplyClick(it)) },
                        onEditComment = { onEvent(ProfileEvent.OnEditComment(it)) },
                        onDeleteComment = { onEvent(ProfileEvent.OnDeleteComment(it)) },
                        onSendComment = { onEvent(ProfileEvent.OnSendComment(it)) },
                        replyingTo = uiState.replyingTo,
                        editingComment = uiState.editingComment,
                        isLoading = uiState.isCommentsLoading
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileTabs(
    activeTab: ProfileTab,
    onTabSelected: (ProfileTab) -> Unit
) {
    PrimaryTabRow(
        selectedTabIndex = activeTab.ordinal,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary,
        divider = {}
    ) {
        Tab(
            selected = activeTab == ProfileTab.POSTS,
            onClick = { onTabSelected(ProfileTab.POSTS) },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_star_outlined),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Posts")
                }
            }
        )
        Tab(
            selected = activeTab == ProfileTab.RECIPES,
            onClick = { onTabSelected(ProfileTab.RECIPES) },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_menu_book),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Recipes")
                }
            }
        )
    }
}

@Composable
fun PrivateProfileView() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_account_circle),
            contentDescription = null,
            modifier = Modifier.size(120.dp),
            tint = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Private profile",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
        )
    }
}

@Composable
fun EmptyState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(48.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
