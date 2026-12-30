package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.MiniMusicBar
import com.example.ui.components.PinLockDialog
import com.example.ui.screens.AdultControlsScreen
import com.example.ui.screens.CreateScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.FriendsScreen
import com.example.ui.screens.MusicScreen
import com.example.ui.screens.MySpaceScreen
import com.example.ui.screens.PlayScreen
import com.example.ui.screens.WatchScreen
import com.example.viewmodel.PlaygroundTab
import com.example.viewmodel.PlaygroundViewModel

private data class NavDest(
    val tab: PlaygroundTab,
    val label: String,
    val filledIcon: ImageVector,
    val outlinedIcon: ImageVector,
)

@Composable
fun PlaygroundAppShell(viewModel: PlaygroundViewModel) {
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val playback by viewModel.playbackState.collectAsStateWithLifecycle()
    val statusMsg by viewModel.statusMessage.collectAsStateWithLifecycle()
    val adultUnlocked by viewModel.adultUnlocked.collectAsStateWithLifecycle()

    var showPinDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMsg) {
        statusMsg?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    val destinations = remember(prefs.friendsEnabled) {
        buildList {
            add(NavDest(PlaygroundTab.WATCH, "Watch", Icons.Filled.PlayCircle, Icons.Outlined.PlayCircle))
            add(NavDest(PlaygroundTab.MUSIC, "Music", Icons.Filled.MusicNote, Icons.Outlined.MusicNote))
            add(NavDest(PlaygroundTab.PLAY, "Play", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports))
            add(NavDest(PlaygroundTab.CREATE, "Create", Icons.Filled.Brush, Icons.Outlined.Brush))
            add(NavDest(PlaygroundTab.EXPLORE, "Explore", Icons.Filled.Explore, Icons.Outlined.Explore))
            add(NavDest(PlaygroundTab.MY_SPACE, "My Space", Icons.Filled.Person, Icons.Outlined.Person))
            if (prefs.friendsEnabled) {
                add(NavDest(PlaygroundTab.FRIENDS, "Friends", Icons.Filled.Group, Icons.Outlined.Group))
            }
        }
    }

    // Check daily screen time limit
    val timeLimitReached = prefs.dailyLimitMinutes > 0 &&
        prefs.minutesUsedToday >= prefs.dailyLimitMinutes &&
        !adultUnlocked &&
        activeTab != PlaygroundTab.ADULTS

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            // Tablet-first layout with side NavigationRail
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    header = {
                        IconButton(
                            onClick = {
                                if (adultUnlocked) {
                                    viewModel.selectTab(PlaygroundTab.ADULTS)
                                } else {
                                    showPinDialog = true
                                }
                            },
                            modifier = Modifier
                                .padding(top = 8.dp)
                                .testTag("rail_adult_lock_button"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (activeTab == PlaygroundTab.ADULTS) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.primaryContainer
                                        },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Adult Controls",
                                    tint = if (activeTab == PlaygroundTab.ADULTS) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    },
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxHeight(),
                ) {
                    Spacer(Modifier.height(8.dp))
                    destinations.forEach { dest ->
                        val selected = activeTab == dest.tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(dest.tab) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.filledIcon else dest.outlinedIcon,
                                    contentDescription = dest.label,
                                )
                            },
                            label = {
                                Text(
                                    dest.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            modifier = Modifier.testTag("nav_${dest.tab.route}"),
                        )
                    }
                }

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (playback.currentTrack != null && activeTab != PlaygroundTab.MUSIC) {
                            MiniMusicBar(
                                playback = playback,
                                onTogglePlay = viewModel::togglePlayPause,
                                onNext = viewModel::skipNextTrack,
                                onOpenMusic = { viewModel.selectTab(PlaygroundTab.MUSIC) },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            )
                        }
                    },
                    modifier = Modifier.weight(1f),
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        MainScreenSwitch(
                            activeTab = activeTab,
                            viewModel = viewModel,
                            onOpenAdultGate = { showPinDialog = true },
                        )
                    }
                }
            }
        } else {
            // Compact phone layout: NavigationBar + top slim brand bar with Adult lock
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .navigationBarsPadding(),
                    ) {
                        if (playback.currentTrack != null && activeTab != PlaygroundTab.MUSIC) {
                            MiniMusicBar(
                                playback = playback,
                                onTogglePlay = viewModel::togglePlayPause,
                                onNext = viewModel::skipNextTrack,
                                onOpenMusic = { viewModel.selectTab(PlaygroundTab.MUSIC) },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                        ) {
                            // On compact width, show primary 5 + My Space inside bottom bar (Friends accessible from My Space!)
                            val compactDests = listOf(
                                NavDest(PlaygroundTab.WATCH, "Watch", Icons.Filled.PlayCircle, Icons.Outlined.PlayCircle),
                                NavDest(PlaygroundTab.MUSIC, "Music", Icons.Filled.MusicNote, Icons.Outlined.MusicNote),
                                NavDest(PlaygroundTab.PLAY, "Play", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports),
                                NavDest(PlaygroundTab.CREATE, "Create", Icons.Filled.Brush, Icons.Outlined.Brush),
                                NavDest(PlaygroundTab.EXPLORE, "Explore", Icons.Filled.Explore, Icons.Outlined.Explore),
                                NavDest(PlaygroundTab.MY_SPACE, "Space", Icons.Filled.Person, Icons.Outlined.Person),
                            )
                            compactDests.forEach { dest ->
                                val selected = activeTab == dest.tab ||
                                    (dest.tab == PlaygroundTab.MY_SPACE && activeTab == PlaygroundTab.FRIENDS)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.filledIcon else dest.outlinedIcon,
                                            contentDescription = dest.label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            dest.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    alwaysShowLabel = true,
                                    modifier = Modifier.testTag("nav_${dest.tab.route}"),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(innerPadding),
                ) {
                    MainScreenSwitch(
                        activeTab = activeTab,
                        viewModel = viewModel,
                        onOpenAdultGate = { showPinDialog = true },
                    )
                }
            }
        }

        // Gentle screen-time pause overlay
        if (timeLimitReached) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.96f))
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.HourglassTop,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                        Text(
                            "Playground Break Time",
                            style = MaterialTheme.typography.headlineLarge,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            "You've played for ${prefs.minutesUsedToday} minutes today. Ask a grown-up if you want more time.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = { showPinDialog = true },
                            modifier = Modifier.testTag("time_limit_unlock_button"),
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Adult Controls")
                        }
                    }
                }
            }
        }

        if (showPinDialog) {
            PinLockDialog(
                onVerify = { pin ->
                    val ok = viewModel.verifyAndUnlockAdult(pin)
                    if (ok) showPinDialog = false
                    ok
                },
                onDismiss = { showPinDialog = false },
            )
        }
    }
}

@Composable
private fun MainScreenSwitch(
    activeTab: PlaygroundTab,
    viewModel: PlaygroundViewModel,
    onOpenAdultGate: () -> Unit,
) {
    Crossfade(targetState = activeTab, label = "tab_crossfade") { tab ->
        when (tab) {
            PlaygroundTab.WATCH -> WatchScreen(viewModel, onOpenAdultGate)
            PlaygroundTab.MUSIC -> MusicScreen(viewModel, onOpenAdultGate)
            PlaygroundTab.PLAY -> PlayScreen(viewModel, onOpenAdultGate)
            PlaygroundTab.CREATE -> CreateScreen(viewModel, onOpenAdultGate)
            PlaygroundTab.EXPLORE -> ExploreScreen(viewModel, onOpenAdultGate)
            PlaygroundTab.MY_SPACE -> MySpaceScreen(viewModel, onOpenAdultGate)
            PlaygroundTab.FRIENDS -> FriendsScreen(viewModel, onBack = { viewModel.selectTab(PlaygroundTab.MY_SPACE) })
            PlaygroundTab.ADULTS -> AdultControlsScreen(viewModel)
        }
    }
}
