package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AvatarBadge
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PrivacyPill
import com.example.viewmodel.PlaygroundViewModel

@Composable
fun FriendsScreen(
    viewModel: PlaygroundViewModel,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val friends by viewModel.friends.collectAsStateWithLifecycle()
    val creations by viewModel.creations.collectAsStateWithLifecycle()
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()

    val sharedCreations = remember(creations) { creations.filter { it.sharedWithFriends } }
    val approvedFriends = remember(friends) { friends.filter { it.approvedByAdult } }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to My Space")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Approved Friends", style = MaterialTheme.typography.displaySmall)
                        Text(
                            "No strangers • No public profiles • Adult-managed",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            Icons.Filled.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                        Text(
                            text = if (prefs.sharingAllowed) {
                                "Sharing is enabled by an adult. Only creations you mark \"Shared\" appear below."
                            } else {
                                "Sharing is currently paused in Adult Controls. All projects stay strictly private."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                }
            }

            item {
                Text("Known Circle", style = MaterialTheme.typography.titleLarge)
            }

            if (approvedFriends.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Filled.Group,
                        title = "No friends added yet",
                        subtitle = "Ask a grown-up to add known friends or cousins inside Adult Controls.",
                    )
                }
            } else {
                items(approvedFriends, key = { it.id }) { friend ->
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AvatarBadge(
                                colorHex = friend.avatarColorHex,
                                shapeKey = friend.avatarShape,
                                iconKey = friend.avatarIcon,
                                size = 54.dp,
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(friend.displayName, style = MaterialTheme.typography.titleMedium)
                                    Icon(
                                        Icons.Filled.VerifiedUser,
                                        contentDescription = "Approved by adult",
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                                Text(
                                    friend.relationLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                if (friend.favoriteNote.isNotBlank()) {
                                    Text(
                                        friend.favoriteNote,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            PrivacyPill(
                                text = if (friend.canViewShared && prefs.sharingAllowed) "Can view shared" else "Private",
                                isShared = friend.canViewShared && prefs.sharingAllowed,
                            )
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(6.dp))
                Text("Deliberately Shared Projects", style = MaterialTheme.typography.titleLarge)
            }

            if (sharedCreations.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Filled.Brush,
                        title = "Nothing shared right now",
                        subtitle = "All of your drawings and videos are private by default. Open Create → Projects to share one intentionally.",
                    )
                }
            } else {
                items(sharedCreations, key = { it.id }) { item ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${item.type.lowercase().replaceFirstChar { it.uppercase() }} • ${item.folder}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            PrivacyPill(text = "Shared", isShared = true)
                        }
                    }
                }
            }
        }
    }
}
