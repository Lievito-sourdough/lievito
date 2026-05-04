package com.lievito.app.feature_profile.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.lievito.app.R
import com.lievito.app.core.util.formatCount
import com.lievito.app.feature_profile.domain.model.Profile

@Composable
fun ProfileSearchResult(
    profile: Profile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (profile.profilePicture.isNotEmpty()) {
            AsyncImage(
                model = profile.profilePicture,
                contentDescription = null,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop,
                fallback = painterResource(R.drawable.ic_account_circle)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = profile.displayName.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f).widthIn(min = 180.dp)) {
            Text(
                text = profile.displayName,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
            )
            val followingText = if (profile.isFollowing) " - following" else ""
            Text(
                text = "@${profile.username} - ${formatCount(profile.followers)} followers$followingText",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                softWrap = false
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileSearchResultPreview() {
    MaterialTheme {
        ProfileSearchResult(
            profile = Profile(
                id = "1",
                username = "myrstad",
                displayName = "Morten Andreas Myrstad",
                profilePicture = "",
                followers = 42,
                following = 0,
                recipes = 0,
                posts = 0,
                bio = "",
                isPrivate = false
            ),
            onClick = {}
        )
    }
}
