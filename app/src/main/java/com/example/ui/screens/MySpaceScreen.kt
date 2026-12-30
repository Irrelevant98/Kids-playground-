package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Skateboarding
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.RoomDecorItem
import com.example.ui.components.AssetDrawables
import com.example.ui.components.AvatarBadge
import com.example.ui.components.PrivacyPill
import com.example.ui.theme.AppThemeId
import com.example.viewmodel.PlaygroundTab
import com.example.viewmodel.PlaygroundViewModel
import kotlin.math.roundToInt

private fun decorIcon(key: String): Pair<ImageVector, Color> = when (key) {
    "plant" -> Icons.Filled.LocalFlorist to Color(0xFF14B894)
    "headphones" -> Icons.Filled.Headphones to Color(0xFF3762FE)
    "trophy" -> Icons.Filled.EmojiEvents to Color(0xFFFFB020)
    "synth" -> Icons.Filled.Piano to Color(0xFF7B61FF)
    "lamp" -> Icons.Filled.Lightbulb to Color(0xFFFF9F1C)
    "skateboard" -> Icons.Filled.Skateboarding to Color(0xFFFF5D73)
    "globe" -> Icons.Filled.Public to Color(0xFF0EA5E9)
    "camera" -> Icons.Filled.CameraAlt to Color(0xFF232844)
    "poster_space" -> Icons.Filled.RocketLaunch to Color(0xFF3B5BFF)
    else -> Icons.Filled.Palette to Color(0xFFFF5D73)
}

@Composable
fun MySpaceScreen(
    viewModel: PlaygroundViewModel,
    onOpenAdultGate: () -> Unit,
) {
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val decor by viewModel.roomDecor.collectAsStateWithLifecycle()
    val videos by viewModel.approvedVideos.collectAsStateWithLifecycle()
    val tracks by viewModel.approvedTracks.collectAsStateWithLifecycle()
    val games by viewModel.approvedGames.collectAsStateWithLifecycle()
    val creations by viewModel.creations.collectAsStateWithLifecycle()

    var showAvatarEditor by remember { mutableStateOf(false) }
    var editingRoom by remember { mutableStateOf(false) }

    val favVideos = remember(videos) { videos.filter { it.isFavorite || it.isSaved } }
    val favTracks = remember(tracks) { tracks.filter { it.isFavorite } }
    val favGames = remember(games) { games.filter { it.isFavorite } }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 920.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("My Space", style = MaterialTheme.typography.displaySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (prefs.friendsEnabled) {
                            OutlinedButton(
                                onClick = { viewModel.selectTab(PlaygroundTab.FRIENDS) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("open_friends_button"),
                            ) {
                                Icon(Icons.Filled.Group, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Friends")
                            }
                        }
                        IconButton(onClick = onOpenAdultGate) {
                            Icon(Icons.Filled.Lock, contentDescription = "Adult Controls")
                        }
                    }
                }
            }

            // Personal Profile & Avatar Card
            item {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AvatarBadge(
                            colorHex = prefs.avatarColorHex,
                            shapeKey = prefs.avatarShape,
                            iconKey = prefs.avatarIcon,
                            size = 72.dp,
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(prefs.nickname, style = MaterialTheme.typography.headlineLarge)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(50),
                                ) {
                                    Text(
                                        prefs.avatarBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                                PrivacyPill(text = "Private Profile")
                            }
                        }
                        Button(
                            onClick = { showAvatarEditor = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("edit_avatar_button"),
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Style")
                        }
                    }
                }
            }

            // Interactive Digital Room
            item {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("My Room", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    if (editingRoom) "Drag items anywhere or tap X to remove" else "Decorate your studio wall & desk",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            FilterChip(
                                selected = editingRoom,
                                onClick = { editingRoom = !editingRoom },
                                label = { Text(if (editingRoom) "Done" else "Decorate") },
                            )
                        }

                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(20.dp)),
                        ) {
                            val roomWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                            val roomHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

                            val previewPainter = if (LocalInspectionMode.current) {
                                painterResource(AssetDrawables.roomBackdrop)
                            } else null
                            AsyncImage(
                                model = AssetDrawables.roomBackdrop,
                                contentDescription = "My studio room backdrop",
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )

                            decor.forEach { item ->
                                DraggableRoomSticker(
                                    item = item,
                                    roomWidthPx = roomWidthPx,
                                    roomHeightPx = roomHeightPx,
                                    editing = editingRoom,
                                    onMove = { nx, ny -> viewModel.moveRoomDecor(item, nx, ny) },
                                    onRemove = { viewModel.removeRoomDecor(item) },
                                )
                            }
                        }

                        if (editingRoom) {
                            val catalog = remember {
                                listOf(
                                    "plant" to "Plant",
                                    "headphones" to "Headphones",
                                    "trophy" to "Trophy",
                                    "synth" to "Synth",
                                    "lamp" to "Lamp",
                                    "skateboard" to "Skateboard",
                                    "globe" to "Globe",
                                    "camera" to "Camera",
                                    "poster_space" to "Rocket Poster",
                                )
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(catalog) { (key, label) ->
                                    val (ic, tint) = decorIcon(key)
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.clickable { viewModel.addRoomDecor(key, label) },
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Icon(ic, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
                                            Text(label, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Custom App Theme Picker
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Custom Theme", style = MaterialTheme.typography.titleLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(AppThemeId.entries) { theme ->
                            val selected = prefs.themeId == theme
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(18.dp),
                                    )
                                    .clickable { viewModel.setTheme(theme) }
                                    .testTag("theme_chip_${theme.name}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(Color(theme.swatchHex)),
                                    )
                                    Text(
                                        theme.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Favorites Vault Summary
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("My Collections", style = MaterialTheme.typography.titleLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StatVaultTile(
                            icon = Icons.Filled.Favorite,
                            count = favVideos.size,
                            label = "Videos",
                            color = Color(0xFFFF5D73),
                            onClick = { viewModel.selectTab(PlaygroundTab.WATCH) },
                            modifier = Modifier.weight(1f),
                        )
                        StatVaultTile(
                            icon = Icons.Filled.MusicNote,
                            count = favTracks.size,
                            label = "Songs",
                            color = Color(0xFF3762FE),
                            onClick = { viewModel.selectTab(PlaygroundTab.MUSIC) },
                            modifier = Modifier.weight(1f),
                        )
                        StatVaultTile(
                            icon = Icons.Filled.SportsEsports,
                            count = favGames.size,
                            label = "Games",
                            color = Color(0xFF14B894),
                            onClick = { viewModel.selectTab(PlaygroundTab.PLAY) },
                            modifier = Modifier.weight(1f),
                        )
                        StatVaultTile(
                            icon = Icons.Filled.Palette,
                            count = creations.size,
                            label = "Projects",
                            color = Color(0xFFFFB020),
                            onClick = { viewModel.selectTab(PlaygroundTab.CREATE) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Favorite Highlights List
            if (favVideos.isNotEmpty() || favTracks.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("Pinned Favorites", style = MaterialTheme.typography.titleMedium)
                            favVideos.take(3).forEach { v ->
                                Text(
                                    "Video • ${v.title}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            favTracks.take(3).forEach { t ->
                                Text(
                                    "Song • ${t.title} — ${t.artist}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showAvatarEditor) {
        AvatarEditorDialog(
            initialName = prefs.nickname,
            initialColorHex = prefs.avatarColorHex,
            initialShape = prefs.avatarShape,
            initialIcon = prefs.avatarIcon,
            initialBadge = prefs.avatarBadge,
            onSave = { name, color, shape, icon, badge ->
                viewModel.updateProfile(name, color, shape, icon, badge)
                showAvatarEditor = false
            },
            onDismiss = { showAvatarEditor = false },
        )
    }
}

@Composable
private fun DraggableRoomSticker(
    item: RoomDecorItem,
    roomWidthPx: Float,
    roomHeightPx: Float,
    editing: Boolean,
    onMove: (Float, Float) -> Unit,
    onRemove: () -> Unit,
) {
    var xPx by remember(item.id, item.xFraction, roomWidthPx) { mutableFloatStateOf(item.xFraction * roomWidthPx) }
    var yPx by remember(item.id, item.yFraction, roomHeightPx) { mutableFloatStateOf(item.yFraction * roomHeightPx) }
    val (icon, tint) = decorIcon(item.decorKey)

    Box(
        modifier = Modifier
            .offset { IntOffset((xPx - 28.dp.toPx()).roundToInt(), (yPx - 28.dp.toPx()).roundToInt()) }
            .pointerInput(editing, item.id) {
                if (!editing) return@pointerInput
                detectDragGestures(
                    onDrag = { change, dragAmount ->
                        change.consume()
                        xPx = (xPx + dragAmount.x).coerceIn(28f, roomWidthPx - 28f)
                        yPx = (yPx + dragAmount.y).coerceIn(28f, roomHeightPx - 28f)
                    },
                    onDragEnd = {
                        onMove(xPx / roomWidthPx, yPx / roomHeightPx)
                    },
                )
            },
    ) {
        Surface(
            color = Color.White.copy(alpha = 0.94f),
            shape = RoundedCornerShape(16.dp),
            shadowElevation = 4.dp,
            modifier = Modifier
                .size(52.dp)
                .border(
                    width = if (editing) 2.dp else 0.dp,
                    color = if (editing) MaterialTheme.colorScheme.primary else Color.Transparent,
                    shape = RoundedCornerShape(16.dp),
                ),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = item.label, tint = tint, modifier = Modifier.size(28.dp))
            }
        }
        if (editing) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error)
                    .clickable(onClick = onRemove),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = "Remove ${item.label}",
                    tint = Color.White,
                    modifier = Modifier.size(12.dp),
                )
            }
        }
    }
}

@Composable
private fun StatVaultTile(
    icon: ImageVector,
    count: Int,
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
            Text(count.toString(), style = MaterialTheme.typography.headlineMedium)
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun AvatarEditorDialog(
    initialName: String,
    initialColorHex: Long,
    initialShape: String,
    initialIcon: String,
    initialBadge: String,
    onSave: (String, Long, String, String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var colorHex by remember { mutableStateOf(initialColorHex) }
    var shape by remember { mutableStateOf(initialShape) }
    var icon by remember { mutableStateOf(initialIcon) }
    var badge by remember { mutableStateOf(initialBadge) }

    val colors = listOf(0xFF3762FE, 0xFFFF5D73, 0xFF14B894, 0xFFFFB020, 0xFF7B61FF, 0xFF0EA5E9)
    val shapes = listOf("ROUNDED", "CIRCLE", "HEX")
    val icons = listOf("rocket", "music", "palette", "gamepad", "bolt", "headphones")
    val badges = listOf("Explorer", "Creator", "Builder", "DJ", "Artist")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Customize Avatar") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AvatarBadge(colorHex = colorHex, shapeKey = shape, iconKey = icon, size = 76.dp)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(18) },
                    label = { Text("Nickname") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    colors.forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(
                                    if (colorHex == hex) 3.dp else 0.dp,
                                    MaterialTheme.colorScheme.onSurface,
                                    CircleShape,
                                )
                                .clickable { colorHex = hex },
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(icons) { key ->
                        FilterChip(
                            selected = icon == key,
                            onClick = { icon = key },
                            label = { Text(key.replaceFirstChar { it.uppercase() }) },
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(shapes) { s ->
                        FilterChip(
                            selected = shape == s,
                            onClick = { shape = s },
                            label = { Text(s.lowercase().replaceFirstChar { it.uppercase() }) },
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(badges) { b ->
                        FilterChip(
                            selected = badge == b,
                            onClick = { badge = b },
                            label = { Text(b) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name, colorHex, shape, icon, badge) }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
