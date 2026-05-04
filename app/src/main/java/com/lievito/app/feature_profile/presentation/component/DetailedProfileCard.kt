package com.lievito.app.feature_profile.presentation.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.lievito.app.R
import com.lievito.app.core.presentation.theme.LievitoTheme
import com.lievito.app.core.util.formatCount
import com.lievito.app.feature_profile.domain.model.Profile

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DetailedProfileCard(
    profile: Profile,
    isMyProfile: Boolean,
    isFollowing: Boolean,
    onEditClick: () -> Unit,
    onFollowClick: () -> Unit,
    onUnfollowClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.extraLarge,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = profile.displayName,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                if (profile.profilePicture.isNotEmpty()) {
                    AsyncImage(
                        model = profile.profilePicture,
                        contentDescription = null,
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop,
                        fallback = painterResource(R.drawable.ic_account_circle)
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_account_circle),
                        contentDescription = null,
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ProfileStat(count = profile.posts, label = "posts")
                        ProfileStat(count = profile.recipes, label = "recipes")
                        ProfileStat(count = profile.followers, label = "followers")
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = profile.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            var showMenu by remember { mutableStateOf(false) }
            val arrowRotation by animateFloatAsState(
                targetValue = if (showMenu) 180f else 0f,
                animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(), // Use a spring for a natural "bounce"
                label = "ArrowRotation"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isMyProfile) {
                    Box() {
                        SplitButtonLayout(
                            leadingButton = {
                                SplitButtonDefaults.LeadingButton(
                                    onClick = onEditClick,
                                ) {
                                    Icon(
                                        painterResource(R.drawable.ic_edit),
                                        "Edit",
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.size(4.dp))
                                    Text("Edit Profile")
                                }
                            },
                            trailingButton = {
                                SplitButtonDefaults.TrailingButton(
                                    onClick = { showMenu = true }
                                ) {
                                    Icon(
                                        painterResource(R.drawable.ic_keyboard_arrow_down),
                                        "more",
                                        modifier = Modifier.graphicsLayer {
                                            rotationZ = arrowRotation
                                        }
                                    )
                                }
                            }
                        )

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            offset = DpOffset(x = (0).dp, y = 8.dp),
                            modifier = Modifier
                                .width(200.dp) // Fixed width feels more "app-like" than wrap_content
                                .background(MaterialTheme.colorScheme.surfaceColorAtElevation(4.dp), shape = RoundedCornerShape(24.dp)),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Settings") },
                                leadingIcon = { Icon(painterResource(R.drawable.ic_settings), null) },
                                onClick = {
                                    showMenu = false
                                    onSettingsClick()
                                    // onSettingsClick() // Replace with your logic
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Sign out") },
                                leadingIcon = { Icon(painterResource(R.drawable.ic_logout), null) },
                                onClick = {
                                    showMenu = false
                                    onLogoutClick()
                                    // onLogoutClick() // Replace with your logic
                                }
                            )
                        }
                    }
                } else {
                    Button(
                        onClick = if (isFollowing) onUnfollowClick else onFollowClick,
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = if (isFollowing) {
                            ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        } else {
                            ButtonDefaults.buttonColors()
                        }
                    ) {
                        Icon(
                            painter = painterResource(if (isFollowing) R.drawable.ic_check else R.drawable.ic_add),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isFollowing) "Following" else "Follow")
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStat(
    count: Int,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.small,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = formatCount(count),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview
@Composable
fun DetailedProfileCardPreview() {
    com.lievito.app.core.util.Preview {
        Column(){

        DetailedProfileCard(
            profile = Profile(
                "a",
                "myrstad",
                "Morten Andreas Myrstad",
                "",
                420,
                42,
                7,
                11,
                "This is my incredibly exciting BIO explaining exactly why I AM using LIEVITO...",
                false,
            ),
            isMyProfile = true,
            isFollowing = false,
            onEditClick = {},
            onFollowClick = {},
            onUnfollowClick = {},
            onSettingsClick = {},
            onLogoutClick = {}
        )
        DetailedProfileCard(
            profile = Profile(
                "a",
                "myrstad",
                "Morten Andreas Myrstad",
                "",
                420,
                42,
                7,
                11,
                "This is my incredibly exciting BIO explaining exactly why I AM using LIEVITO...",
                false,
            ),
            isMyProfile = false,
            isFollowing = false,
            onEditClick = {},
            onFollowClick = {},
            onUnfollowClick = {},
            onSettingsClick = {},
            onLogoutClick = {}
        )
    }
    }
}
