package com.lievito.app.feature_posts.presentation.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.carousel.HorizontalCenteredHeroCarousel
import androidx.compose.material3.carousel.rememberCarouselState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.lievito.app.R
import com.lievito.app.core.util.formatCount
import com.lievito.app.core.util.DateUtils
import com.lievito.app.feature_posts.domain.model.Post
import com.lievito.app.feature_posts.domain.model.User

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialPost(
    post: Post,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    modifier: Modifier = Modifier,
    onEditClick: ((postId: String) -> Unit)? = null,
    onAuthorClick: ((userId: String) -> Unit)? = null,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.extraLarge,
        modifier = modifier
            .padding(horizontal = 8.dp)
            .clickable { /* Navigate to post detail maybe? */ }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(enabled = onAuthorClick != null && post.author.userId.isNotEmpty()) {
                            onAuthorClick?.invoke(post.author.userId)
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (post.author.profilePicture.isNotEmpty())
                        AsyncImage(
                            model = post.author.profilePicture,
                            contentDescription = null,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop,
                            fallback = painterResource(R.drawable.ic_account_circle)
                        )
                    else
                        Icon(
                            painter = painterResource(R.drawable.ic_account_circle),
                            contentDescription = null,
                            modifier = Modifier.size(40.dp)
                        )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = post.author.displayName,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${DateUtils.formatRelativeTime(post.createdAt)} by ${post.author.username}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (onEditClick != null) {
                    IconButton(
                        onClick = {
                            onEditClick(post.id)
                        },
                        modifier = Modifier.size(32.dp),
                        colors = IconButtonDefaults.filledTonalIconButtonColors()
                    ) {
                        Icon(
                            painter = painterResource(
                                R.drawable.ic_edit
                            ),
                            contentDescription = "edit",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = post.title,
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                ),
            )
            Spacer(modifier = Modifier.height(8.dp))

            var isExpanded by remember { mutableStateOf(false) }
            var showViewMore by remember { mutableStateOf(false) }

            Column {
                Text(
                    text = post.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = if (isExpanded) Int.MAX_VALUE else 3,
                    onTextLayout = { textLayoutResult ->
                        if (textLayoutResult.hasVisualOverflow || textLayoutResult.lineCount > 3) {
                            showViewMore = true
                        }
                    }
                )
                if (showViewMore) {
                    Text(
                        text = if (isExpanded) "View less" else "View more",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier
                            .clickable { isExpanded = isExpanded.not() }
                            .padding(vertical = 4.dp)
                    )
                }
            }

            if (post.images.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                if (post.images.size == 1) {
                    AsyncImage(
                        model = post.images[0],
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .clip(MaterialTheme.shapes.extraLarge),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    HorizontalCenteredHeroCarousel(
                        state = rememberCarouselState { post.images.size },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp),
                        itemSpacing = 8.dp
                    ) { index ->
                        AsyncImage(
                            model = post.images[index],
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize()
                                .maskClip(MaterialTheme.shapes.extraLarge),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onCommentClick,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .height(32.dp)
                            .widthIn(min = 64.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_comment),
                                contentDescription = "Comments",
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = formatCount(post.commentsCount),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    IconButton(
                        onClick = onLikeClick,
                        colors = if (!post.isLikedByMe) IconButtonDefaults.filledTonalIconButtonColors() else IconButtonDefaults.filledIconButtonColors(),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .height(32.dp)
                            .widthIn(min = 64.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            val icon =
                                if (post.isLikedByMe) painterResource(R.drawable.ic_favorite_filled)
                                else painterResource(R.drawable.ic_favorite_border)
                            Icon(
                                painter = icon,
                                contentDescription = "Likes",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = formatCount(post.likesCount),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SocialPostPreview() {
    val mockUser = User(
        userId = "1",
        username = "morten",
        displayName = "Morten Andreas Myrstad",
        profilePicture = ""
    )
    val mockPost = Post(
        id = "1",
        title = "My tenth attemt at a sourdough! And a very long title <3",
        content = "For the third time i have finally gotten a good sourdough and just had to share you know? This is a huge step for me and a huge step for sourdough kind....",
        createdAt = "2 weeks ago",
        updatedAt = "",
        author = mockUser,
        commentsCount = 9999,
        likesCount = 4444,
        images = listOf()
    )

    MaterialTheme {
        SocialPost(
            post = mockPost,
            onLikeClick = {},
            onCommentClick = {}
        )
    }
}
