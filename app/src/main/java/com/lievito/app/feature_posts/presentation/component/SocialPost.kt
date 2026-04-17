package com.lievito.app.feature_posts.presentation.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.material3.carousel.HorizontalCenteredHeroCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.VerticalAlignmentLine
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.lievito.app.R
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
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(
            modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = post.title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                ),
            )
            if (onEditClick != null) {
                IconButton(
                    onClick = {
                        onEditClick(post.id)
                    },
                    modifier = Modifier.align(Alignment.Top).size(32.dp),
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
        Spacer(modifier = Modifier.height(4.dp))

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

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Author Info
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
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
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

            // Interactions
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onCommentClick) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(R.drawable.ic_comment),
                            contentDescription = "Comments",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = post.commentsCount.toString(), style = MaterialTheme.typography.labelMedium)
                    }
                }
                
                IconButton(onClick = onLikeClick) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val icon = if (post.isLikedByMe) painterResource(R.drawable.ic_favorite_filled)
                            else painterResource(R.drawable.ic_favorite_border)
                        Icon(
                            painter = icon,
                            contentDescription = "Likes",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = post.likesCount.toString(), style = MaterialTheme.typography.labelMedium)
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
        commentsCount = 8,
        likesCount = 44,
        images = listOf("", "", "")
    )
    
    MaterialTheme {
        SocialPost(
            post = mockPost,
            onLikeClick = {},
            onCommentClick = {}
        )
    }
}
