package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.PlaylistItem
import com.example.data.TrackItem
import com.example.ui.components.AssetDrawables
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.formatDurationSec
import com.example.viewmodel.PlaygroundViewModel

@Composable
fun MusicScreen(
    viewModel: PlaygroundViewModel,
    onOpenAdultGate: () -> Unit,
) {
    val tracks by viewModel.approvedTracks.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val history by viewModel.trackHistory.collectAsStateWithLifecycle()
    val playback by viewModel.playbackState.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreatePlaylist by remember { mutableStateOf(false) }
    var playlistPickerTrack by remember { mutableStateOf<TrackItem?>(null) }

    val context = LocalContext.current
    // Zero-permission SAF local audio file picker
    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            val displayName = uri.lastPathSegment
                ?.substringAfterLast('/')
                ?.substringBeforeLast('.')
                ?.replace('_', ' ')
                ?: "My Audio Track"
            viewModel.addLocalAudioTrack(displayName, "Local Device", uri.toString())
        }
    }

    val currentTrack = playback.currentTrack ?: tracks.firstOrNull()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text("Music", style = MaterialTheme.typography.displaySmall)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                "Separate kids library • No ads",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedButton(
                            onClick = { audioPicker.launch(arrayOf("audio/*")) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("import_audio_button"),
                        ) {
                            Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add File")
                        }
                        IconButton(onClick = onOpenAdultGate) {
                            Icon(Icons.Filled.Lock, contentDescription = "Adult Controls")
                        }
                    }
                }
            }

            // Now Playing Hero Card
            if (currentTrack != null) {
                item {
                    val isCurrentLoaded = playback.currentTrack?.id == currentTrack.id
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = Color(0xFF14182B),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box {
                            val previewPainter = if (LocalInspectionMode.current) {
                                painterResource(AssetDrawables.musicWaves)
                            } else null
                            AsyncImage(
                                model = AssetDrawables.musicWaves,
                                contentDescription = "Album artwork",
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                alpha = 0.52f,
                                modifier = Modifier
                                    .matchParentSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                Color(currentTrack.accentHex).copy(alpha = 0.72f),
                                                Color(0xFF101324).copy(alpha = 0.9f),
                                            ),
                                        ),
                                    ),
                            )
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(Color.White.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.MusicNote,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(32.dp),
                                        )
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isCurrentLoaded && playback.isPlaying) "NOW PLAYING" else "UP NEXT",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.78f),
                                        )
                                        Text(
                                            text = currentTrack.title,
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${currentTrack.artist} • ${currentTrack.album}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White.copy(alpha = 0.8f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.toggleTrackFavorite(currentTrack) },
                                    ) {
                                        Icon(
                                            imageVector = if (currentTrack.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                            contentDescription = "Favorite song",
                                            tint = if (currentTrack.isFavorite) Color(0xFFFF6B81) else Color.White,
                                        )
                                    }
                                }

                                // Progress slider
                                val maxDur = if (isCurrentLoaded) playback.durationSec else currentTrack.durationSec
                                val pos = if (isCurrentLoaded) playback.positionSec else 0
                                Column {
                                    Slider(
                                        value = pos.toFloat().coerceIn(0f, maxDur.coerceAtLeast(1).toFloat()),
                                        onValueChange = {
                                            if (isCurrentLoaded) viewModel.seekAudio(it.toInt())
                                        },
                                        valueRange = 0f..maxDur.coerceAtLeast(1).toFloat(),
                                        modifier = Modifier.testTag("music_seek_slider"),
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            formatDurationSec(pos),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.75f),
                                        )
                                        Text(
                                            formatDurationSec(maxDur),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.75f),
                                        )
                                    }
                                }

                                // Controls
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    IconButton(onClick = viewModel::toggleShuffle) {
                                        Icon(
                                            Icons.Filled.Shuffle,
                                            contentDescription = "Shuffle",
                                            tint = if (playback.shuffleEnabled) Color(0xFF4FFFD4) else Color.White.copy(alpha = 0.65f),
                                        )
                                    }
                                    IconButton(onClick = viewModel::skipPrevTrack) {
                                        Icon(
                                            Icons.Filled.SkipPrevious,
                                            contentDescription = "Previous",
                                            tint = Color.White,
                                            modifier = Modifier.size(30.dp),
                                        )
                                    }
                                    FilledIconButton(
                                        onClick = {
                                            if (isCurrentLoaded) viewModel.togglePlayPause()
                                            else viewModel.playTrack(currentTrack)
                                        },
                                        colors = IconButtonDefaults.filledIconButtonColors(
                                            containerColor = Color.White,
                                            contentColor = Color(0xFF14182B),
                                        ),
                                        modifier = Modifier
                                            .size(56.dp)
                                            .testTag("music_play_pause_button"),
                                    ) {
                                        Icon(
                                            imageVector = if (isCurrentLoaded && playback.isPlaying) {
                                                Icons.Filled.Pause
                                            } else {
                                                Icons.Filled.PlayArrow
                                            },
                                            contentDescription = if (isCurrentLoaded && playback.isPlaying) "Pause" else "Play",
                                            modifier = Modifier.size(30.dp),
                                        )
                                    }
                                    IconButton(onClick = viewModel::skipNextTrack) {
                                        Icon(
                                            Icons.Filled.SkipNext,
                                            contentDescription = "Next",
                                            tint = Color.White,
                                            modifier = Modifier.size(30.dp),
                                        )
                                    }
                                    IconButton(onClick = viewModel::toggleRepeat) {
                                        Icon(
                                            Icons.Filled.Repeat,
                                            contentDescription = "Repeat",
                                            tint = if (playback.repeatEnabled) Color(0xFF4FFFD4) else Color.White.copy(alpha = 0.65f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Tabs
            item {
                val titles = listOf("Songs", "Playlists", "Favorites", "History")
                SecondaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                ) {
                    titles.forEachIndexed { idx, label ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        )
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    items(tracks, key = { it.id }) { track ->
                        TrackRowCard(
                            track = track,
                            isActive = playback.currentTrack?.id == track.id,
                            isPlaying = playback.isPlaying && playback.currentTrack?.id == track.id,
                            onPlay = { viewModel.playTrack(track) },
                            onToggleFav = { viewModel.toggleTrackFavorite(track) },
                            onAddToPlaylist = { playlistPickerTrack = track },
                        )
                    }
                }

                1 -> {
                    item {
                        Button(
                            onClick = { showCreatePlaylist = true },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("create_playlist_button"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Create New Playlist")
                        }
                    }
                    if (playlists.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                icon = Icons.AutoMirrored.Filled.QueueMusic,
                                title = "No playlists yet",
                                subtitle = "Group your favorite approved songs into your own custom mixes.",
                            )
                        }
                    } else {
                        items(playlists, key = { it.id }) { pl ->
                            val plTracks = pl.trackIds().mapNotNull { id -> tracks.firstOrNull { it.id == id } }
                            PlaylistCard(
                                playlist = pl,
                                trackCount = plTracks.size,
                                onPlayFirst = { plTracks.firstOrNull()?.let { viewModel.playTrack(it) } },
                                onDelete = { viewModel.deletePlaylist(pl) },
                            )
                        }
                    }
                }

                2 -> {
                    val favs = tracks.filter { it.isFavorite }
                    if (favs.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                icon = Icons.Filled.FavoriteBorder,
                                title = "No favorite songs yet",
                                subtitle = "Tap the heart next to any song to keep it here.",
                            )
                        }
                    } else {
                        items(favs, key = { it.id }) { track ->
                            TrackRowCard(
                                track = track,
                                isActive = playback.currentTrack?.id == track.id,
                                isPlaying = playback.isPlaying && playback.currentTrack?.id == track.id,
                                onPlay = { viewModel.playTrack(track) },
                                onToggleFav = { viewModel.toggleTrackFavorite(track) },
                                onAddToPlaylist = { playlistPickerTrack = track },
                            )
                        }
                    }
                }

                3 -> {
                    if (history.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                icon = Icons.Filled.History,
                                title = "Listening history is empty",
                                subtitle = "Your listening stays right here on this device—completely separate from adult accounts.",
                            )
                        }
                    } else {
                        items(history, key = { it.id }) { track ->
                            TrackRowCard(
                                track = track,
                                isActive = playback.currentTrack?.id == track.id,
                                isPlaying = playback.isPlaying && playback.currentTrack?.id == track.id,
                                onPlay = { viewModel.playTrack(track) },
                                onToggleFav = { viewModel.toggleTrackFavorite(track) },
                                onAddToPlaylist = { playlistPickerTrack = track },
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showCreatePlaylist) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreatePlaylist = false },
            title = { Text("New Playlist") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Playlist name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.createPlaylist(name, emptyList())
                        showCreatePlaylist = false
                    },
                    enabled = name.isNotBlank(),
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylist = false }) { Text("Cancel") }
            },
        )
    }

    playlistPickerTrack?.let { track ->
        AlertDialog(
            onDismissRequest = { playlistPickerTrack = null },
            title = { Text("Add \"${track.title}\"") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (playlists.isEmpty()) {
                        Text("Create a playlist first on the Playlists tab.")
                    } else {
                        playlists.forEach { pl ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.addTrackToPlaylist(pl, track.id)
                                        playlistPickerTrack = null
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = null)
                                    Spacer(Modifier.width(10.dp))
                                    Text(pl.name, style = MaterialTheme.typography.titleSmall)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { playlistPickerTrack = null }) { Text("Done") }
            },
        )
    }
}

@Composable
private fun TrackRowCard(
    track: TrackItem,
    isActive: Boolean,
    isPlaying: Boolean,
    onPlay: () -> Unit,
    onToggleFav: () -> Unit,
    onAddToPlaylist: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.surface
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPlay),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(track.accentHex)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color.White,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    track.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${track.artist} • ${track.genre} • ${formatDurationSec(track.durationSec)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onAddToPlaylist) {
                Icon(
                    Icons.AutoMirrored.Filled.PlaylistAdd,
                    contentDescription = "Add to playlist",
                )
            }
            IconButton(onClick = onToggleFav) {
                Icon(
                    imageVector = if (track.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Toggle favorite",
                    tint = if (track.isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PlaylistCard(
    playlist: PlaylistItem,
    trackCount: Int,
    onPlayFirst: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPlayFirst),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(playlist.accentHex)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = null, tint = Color.White)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(playlist.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    "$trackCount approved songs",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onPlayFirst) {
                Icon(Icons.Filled.PlayArrow, contentDescription = "Play playlist")
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Filled.DeleteOutline,
                    contentDescription = "Delete playlist",
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}
