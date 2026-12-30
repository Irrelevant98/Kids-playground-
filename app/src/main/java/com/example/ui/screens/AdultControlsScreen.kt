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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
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
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viewmodel.PlaygroundViewModel

@Composable
fun AdultControlsScreen(viewModel: PlaygroundViewModel) {
    BackHandler { viewModel.lockAdultControls() }

    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val videos by viewModel.allVideos.collectAsStateWithLifecycle()
    val tracks by viewModel.allTracks.collectAsStateWithLifecycle()
    val games by viewModel.allGames.collectAsStateWithLifecycle()
    val websites by viewModel.allWebsites.collectAsStateWithLifecycle()
    val requests by viewModel.websiteRequests.collectAsStateWithLifecycle()
    val friends by viewModel.friends.collectAsStateWithLifecycle()
    val storage by viewModel.storageBytes.collectAsStateWithLifecycle()

    val sections = listOf("Videos", "Music", "Websites", "Games", "Friends", "Limits")
    var selectedSection by remember { mutableIntStateOf(0) }

    var showAddVideo by remember { mutableStateOf(false) }
    var showAddTrack by remember { mutableStateOf(false) }
    var showAddSite by remember { mutableStateOf(false) }
    var showAddGame by remember { mutableStateOf(false) }
    var showAddFriend by remember { mutableStateOf(false) }
    var showPinChange by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 920.dp),
        ) {
            // Top bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Adult Controls", style = MaterialTheme.typography.headlineLarge)
                            Text(
                                if (prefs.isDefaultPin) "Using demo PIN 1234 — change anytime in Limits"
                                else "PIN protected • Stored locally",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        OutlinedButton(
                            onClick = { viewModel.lockAdultControls() },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("lock_exit_adult_button"),
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Lock & Exit")
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(sections.indices.toList()) { idx ->
                            val label = sections[idx]
                            val pendingCount = if (label == "Websites") {
                                requests.count { it.status == "PENDING" }
                            } else 0
                            FilterChip(
                                selected = selectedSection == idx,
                                onClick = { selectedSection = idx },
                                label = {
                                    Text(if (pendingCount > 0) "$label ($pendingCount)" else label)
                                },
                                modifier = Modifier.testTag("adult_tab_${label.lowercase()}"),
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (selectedSection) {
                    // VIDEOS
                    0 -> {
                        item {
                            Button(
                                onClick = { showAddVideo = true },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Add Approved Video or YouTube Kids Link")
                            }
                        }
                        items(videos, key = { it.id }) { v ->
                            ManageRowCard(
                                title = v.title,
                                subtitle = "${v.creator} • ${v.category} • ${v.sourceType}",
                                checked = v.approved,
                                onToggle = { viewModel.setVideoApproved(v, it) },
                                onDelete = { viewModel.deleteVideo(v) },
                            )
                        }
                    }

                    // MUSIC
                    1 -> {
                        item {
                            Button(
                                onClick = { showAddTrack = true },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Add Approved Music Track")
                            }
                        }
                        items(tracks, key = { it.id }) { t ->
                            ManageRowCard(
                                title = t.title,
                                subtitle = "${t.artist} • ${t.genre}",
                                checked = t.approved,
                                onToggle = { viewModel.setTrackApproved(t, it) },
                                onDelete = { viewModel.deleteTrack(t) },
                            )
                        }
                    }

                    // WEBSITES & REQUESTS
                    2 -> {
                        val pending = requests.filter { it.status == "PENDING" }
                        if (pending.isNotEmpty()) {
                            item {
                                Text("Pending Requests", style = MaterialTheme.typography.titleLarge)
                            }
                            items(pending, key = { it.id }) { req ->
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                    ),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(req.requestedDomain, style = MaterialTheme.typography.titleMedium)
                                            Text(req.reason, style = MaterialTheme.typography.bodyMedium)
                                        }
                                        IconButton(onClick = { viewModel.resolveWebsiteRequest(req, true) }) {
                                            Icon(Icons.Filled.Check, contentDescription = "Approve site", tint = MaterialTheme.colorScheme.tertiary)
                                        }
                                        IconButton(onClick = { viewModel.resolveWebsiteRequest(req, false) }) {
                                            Icon(Icons.Filled.Close, contentDescription = "Deny site", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            Button(
                                onClick = { showAddSite = true },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Add Website to Whitelist")
                            }
                        }
                        items(websites, key = { it.id }) { site ->
                            ManageRowCard(
                                title = site.title,
                                subtitle = site.domain,
                                checked = site.approved,
                                onToggle = { viewModel.setWebsiteApproved(site, it) },
                                onDelete = { viewModel.deleteWebsite(site) },
                            )
                        }
                    }

                    // GAMES
                    3 -> {
                        item {
                            Button(
                                onClick = { showAddGame = true },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Add Approved Game / Activity")
                            }
                        }
                        items(games, key = { it.id }) { g ->
                            ManageRowCard(
                                title = g.title,
                                subtitle = "${g.category} • ${g.subtitle}",
                                checked = g.approved,
                                onToggle = { viewModel.setGameApproved(g, it) },
                                onDelete = { viewModel.deleteGame(g) },
                            )
                        }
                    }

                    // FRIENDS & SHARING
                    4 -> {
                        item {
                            Card(shape = RoundedCornerShape(20.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    ToggleSettingRow(
                                        title = "Enable Friends Section",
                                        subtitle = "Only known, adult-approved friends appear. Zero stranger discovery.",
                                        checked = prefs.friendsEnabled,
                                        onCheckedChange = viewModel::setFriendsEnabled,
                                    )
                                    ToggleSettingRow(
                                        title = "Allow Intentional Sharing",
                                        subtitle = "Lets child manually mark creations as shared with approved friends.",
                                        checked = prefs.sharingAllowed,
                                        onCheckedChange = viewModel::setSharingAllowed,
                                    )
                                }
                            }
                        }
                        item {
                            Button(
                                onClick = { showAddFriend = true },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Add Known Friend")
                            }
                        }
                        items(friends, key = { it.id }) { f ->
                            ManageRowCard(
                                title = f.displayName,
                                subtitle = "${f.relationLabel} • Can view shared",
                                checked = f.canViewShared,
                                onToggle = { viewModel.toggleFriendCanView(f) },
                                onDelete = { viewModel.deleteFriend(f) },
                            )
                        }
                    }

                    // LIMITS & STORAGE
                    5 -> {
                        item {
                            Card(shape = RoundedCornerShape(22.dp)) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Text("Daily Usage Limit", style = MaterialTheme.typography.titleLarge)
                                    Text(
                                        if (prefs.dailyLimitMinutes == 0) "No daily limit set"
                                        else "${prefs.minutesUsedToday} / ${prefs.dailyLimitMinutes} minutes used today",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Slider(
                                        value = prefs.dailyLimitMinutes.toFloat(),
                                        onValueChange = { viewModel.setDailyLimit((it / 15f).toInt() * 15) },
                                        valueRange = 0f..180f,
                                        steps = 11,
                                    )
                                    OutlinedButton(onClick = viewModel::resetUsageToday) {
                                        Text("Reset Today's Timer")
                                    }
                                }
                            }
                        }

                        item {
                            val totalKb = (storage.first + storage.second) / 1024.0
                            val artKb = storage.first / 1024.0
                            val vidKb = storage.second / 1024.0
                            Card(shape = RoundedCornerShape(22.dp)) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Filled.Storage, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Text("Local Storage & Backups", style = MaterialTheme.typography.titleLarge)
                                    }
                                    Text(
                                        "Total local studio files: %.1f KB (Drawings: %.1f KB • Videos: %.1f KB)"
                                            .format(totalKb, artKb, vidKb),
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                    Text(
                                        "All creations, playlists, favorites, and preferences are stored strictly on-device with zero automatic cloud uploads.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        item {
                            Card(shape = RoundedCornerShape(22.dp)) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Filled.Security, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                        Text("Security & PIN", style = MaterialTheme.typography.titleLarge)
                                    }
                                    Button(onClick = { showPinChange = true }) {
                                        Text("Change 4-Digit Adult PIN")
                                    }
                                    Text(
                                        "MVP Notes: Cross-device friend pairing, cloud backup, and live YouTube Kids catalog API require optional backend integration in a future phase.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }

    if (showAddVideo) {
        var title by remember { mutableStateOf("") }
        var creator by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Science") }
        var url by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddVideo = false },
            title = { Text("Add Approved Video") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(creator, { creator = it }, label = { Text("Creator / Channel") }, singleLine = true)
                    OutlinedTextField(category, { category = it }, label = { Text("Category") }, singleLine = true)
                    OutlinedTextField(url, { url = it }, label = { Text("Optional YouTube Kids URL") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addVideo(title, creator, category, "", url.ifBlank { null })
                        showAddVideo = false
                    },
                    enabled = title.isNotBlank(),
                ) { Text("Add") }
            },
            dismissButton = { TextButton({ showAddVideo = false }) { Text("Cancel") } },
        )
    }

    if (showAddTrack) {
        var title by remember { mutableStateOf("") }
        var artist by remember { mutableStateOf("") }
        var genre by remember { mutableStateOf("Upbeat") }
        AlertDialog(
            onDismissRequest = { showAddTrack = false },
            title = { Text("Add Approved Song") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Song title") }, singleLine = true)
                    OutlinedTextField(artist, { artist = it }, label = { Text("Artist") }, singleLine = true)
                    OutlinedTextField(genre, { genre = it }, label = { Text("Genre") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addTrack(title, artist, genre)
                        showAddTrack = false
                    },
                    enabled = title.isNotBlank(),
                ) { Text("Add") }
            },
            dismissButton = { TextButton({ showAddTrack = false }) { Text("Cancel") } },
        )
    }

    if (showAddSite) {
        var title by remember { mutableStateOf("") }
        var domain by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddSite = false },
            title = { Text("Whitelist Website") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Site name") }, singleLine = true)
                    OutlinedTextField(domain, { domain = it }, label = { Text("Domain (e.g. nasa.gov)") }, singleLine = true)
                    OutlinedTextField(desc, { desc = it }, label = { Text("Short description") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addWebsite(title, domain, "Approved", desc)
                        showAddSite = false
                    },
                    enabled = domain.isNotBlank(),
                ) { Text("Approve") }
            },
            dismissButton = { TextButton({ showAddSite = false }) { Text("Cancel") } },
        )
    }

    if (showAddGame) {
        var title by remember { mutableStateOf("") }
        var sub by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddGame = false },
            title = { Text("Add Game / Activity") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(sub, { sub = it }, label = { Text("Description") }, singleLine = true)
                    OutlinedTextField(url, { url = it }, label = { Text("Approved URL") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addGame(title, sub, "Web Approved", url)
                        showAddGame = false
                    },
                    enabled = title.isNotBlank(),
                ) { Text("Add") }
            },
            dismissButton = { TextButton({ showAddGame = false }) { Text("Cancel") } },
        )
    }

    if (showAddFriend) {
        var name by remember { mutableStateOf("") }
        var relation by remember { mutableStateOf("School Friend") }
        AlertDialog(
            onDismissRequest = { showAddFriend = false },
            title = { Text("Add Known Friend") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("First name & initial") }, singleLine = true)
                    OutlinedTextField(relation, { relation = it }, label = { Text("How you know them") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addFriend(name, relation, 0xFF3762FE, "rocket")
                        showAddFriend = false
                    },
                    enabled = name.isNotBlank(),
                ) { Text("Add") }
            },
            dismissButton = { TextButton({ showAddFriend = false }) { Text("Cancel") } },
        )
    }

    if (showPinChange) {
        var pinInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPinChange = false },
            title = { Text("Set New 4-Digit PIN") },
            text = {
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { if (it.length <= 4 && it.all { ch -> ch.isDigit() }) pinInput = it },
                    label = { Text("4 digits") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.changeAdultPin(pinInput)
                        showPinChange = false
                    },
                    enabled = pinInput.length == 4,
                ) { Text("Save PIN") }
            },
            dismissButton = { TextButton({ showPinChange = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun ManageRowCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Switch(checked = checked, onCheckedChange = onToggle)
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
