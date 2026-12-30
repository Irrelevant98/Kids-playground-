package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppContainer
import com.example.data.CreationItem
import com.example.data.FriendEntry
import com.example.data.GameItem
import com.example.data.PlaybackState
import com.example.data.PlaylistItem
import com.example.data.PlaygroundAudioPlayer
import com.example.data.PlaygroundPrefs
import com.example.data.RoomDecorItem
import com.example.data.TrackItem
import com.example.data.VideoItem
import com.example.data.WebsiteEntry
import com.example.data.WebsiteRequest
import com.example.data.sha256
import com.example.ui.theme.AppThemeId
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class PlaygroundTab(val route: String) {
    WATCH("watch"),
    MUSIC("music"),
    PLAY("play"),
    CREATE("create"),
    EXPLORE("explore"),
    MY_SPACE("my_space"),
    FRIENDS("friends"),
    ADULTS("adults"),
}

class PlaygroundViewModel(application: Application) : AndroidViewModel(application) {
    private val container = AppContainer(application)
    private val repo = container.repository

    val audioPlayer = PlaygroundAudioPlayer(application) {
        viewModelScope.launch { skipNextTrack() }
    }

    val playbackState: StateFlow<PlaybackState> = audioPlayer.state

    val prefs: StateFlow<PlaygroundPrefs> = repo.prefs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlaygroundPrefs())

    val allVideos: StateFlow<List<VideoItem>> = repo.videos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val approvedVideos: StateFlow<List<VideoItem>> = repo.approvedVideos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTracks: StateFlow<List<TrackItem>> = repo.tracks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val approvedTracks: StateFlow<List<TrackItem>> = repo.approvedTracks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trackHistory: StateFlow<List<TrackItem>> = repo.trackHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlists: StateFlow<List<PlaylistItem>> = repo.playlists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allGames: StateFlow<List<GameItem>> = repo.games
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val approvedGames: StateFlow<List<GameItem>> = repo.approvedGames
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val creations: StateFlow<List<CreationItem>> = repo.creations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allWebsites: StateFlow<List<WebsiteEntry>> = repo.websites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val approvedWebsites: StateFlow<List<WebsiteEntry>> = repo.approvedWebsites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val websiteRequests: StateFlow<List<WebsiteRequest>> = repo.websiteRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val friends: StateFlow<List<FriendEntry>> = repo.friends
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val roomDecor: StateFlow<List<RoomDecorItem>> = repo.roomDecor
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeTab = MutableStateFlow(PlaygroundTab.WATCH)
    val activeTab: StateFlow<PlaygroundTab> = _activeTab.asStateFlow()

    private val _pendingBrowserUrl = MutableStateFlow<String?>(null)
    val pendingBrowserUrl: StateFlow<String?> = _pendingBrowserUrl.asStateFlow()

    private val _adultUnlocked = MutableStateFlow(false)
    val adultUnlocked: StateFlow<Boolean> = _adultUnlocked.asStateFlow()

    private val _storageBytes = MutableStateFlow(0L to 0L)
    val storageBytes: StateFlow<Pair<Long, Long>> = _storageBytes.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
            refreshStorageStats()
        }
        // Track session usage time once per minute for optional adult daily limits
        viewModelScope.launch {
            while (isActive) {
                delay(60_000L)
                if (!_adultUnlocked.value) {
                    repo.incrementUsageMinute()
                }
            }
        }
    }

    fun selectTab(tab: PlaygroundTab) {
        if (tab == PlaygroundTab.FRIENDS && !prefs.value.friendsEnabled) return
        _activeTab.value = tab
    }

    fun openUrlInExplore(url: String) {
        _pendingBrowserUrl.value = url
        _activeTab.value = PlaygroundTab.EXPLORE
    }

    fun clearPendingBrowserUrl() {
        _pendingBrowserUrl.value = null
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun postMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun verifyAndUnlockAdult(pin: String): Boolean {
        val ok = sha256(pin) == prefs.value.pinHash
        if (ok) {
            _adultUnlocked.value = true
            _activeTab.value = PlaygroundTab.ADULTS
            refreshStorageStats()
        }
        return ok
    }

    fun verifyPinOnly(pin: String): Boolean = sha256(pin) == prefs.value.pinHash

    fun lockAdultControls() {
        _adultUnlocked.value = false
        if (_activeTab.value == PlaygroundTab.ADULTS) {
            _activeTab.value = PlaygroundTab.WATCH
        }
    }

    fun changeAdultPin(newPin: String) {
        if (newPin.length == 4 && newPin.all { it.isDigit() }) {
            viewModelScope.launch {
                repo.setPin(newPin)
                postMessage("PIN updated")
            }
        }
    }

    fun refreshStorageStats() {
        viewModelScope.launch {
            _storageBytes.value = repo.computeLocalStorageBytes()
        }
    }

    // Video actions
    fun toggleVideoFavorite(video: VideoItem) {
        viewModelScope.launch { repo.updateVideo(video.copy(isFavorite = !video.isFavorite)) }
    }

    fun toggleVideoSaved(video: VideoItem) {
        viewModelScope.launch {
            repo.updateVideo(video.copy(isSaved = !video.isSaved))
            postMessage(if (!video.isSaved) "Saved to My Space" else "Removed from Saved")
        }
    }

    fun setVideoApproved(video: VideoItem, approved: Boolean) {
        viewModelScope.launch { repo.updateVideo(video.copy(approved = approved)) }
    }

    fun addVideo(title: String, creator: String, category: String, description: String, url: String?) {
        viewModelScope.launch {
            val cleanUrl = url?.trim()?.takeIf { it.isNotEmpty() }
            repo.addVideo(
                VideoItem(
                    title = title.trim(),
                    creator = creator.trim().ifEmpty { "Adult Approved" },
                    category = category.ifEmpty { "Explore" },
                    durationLabel = if (cleanUrl != null) "Link" else "1:30",
                    description = description.trim().ifEmpty { "Added by a grown-up." },
                    sourceType = if (cleanUrl != null) "YOUTUBE_KIDS_LINK" else "CURATED_DEMO",
                    externalUrl = cleanUrl,
                    artworkKey = if (category == "Space") "watch_space" else "",
                    gradientStartHex = 0xFF3762FE,
                    gradientEndHex = 0xFF14B894,
                    approved = true,
                ),
            )
            postMessage("Video added")
        }
    }

    fun deleteVideo(video: VideoItem) {
        viewModelScope.launch { repo.deleteVideo(video) }
    }

    // Music actions
    fun playTrack(track: TrackItem) {
        audioPlayer.playTrack(track)
        viewModelScope.launch {
            repo.updateTrack(
                track.copy(
                    playCount = track.playCount + 1,
                    lastPlayedAt = System.currentTimeMillis(),
                ),
            )
            repo.addListeningSeconds(track.durationSec.toLong())
        }
    }

    fun togglePlayPause() = audioPlayer.togglePlayPause()

    fun seekAudio(sec: Int) = audioPlayer.seekTo(sec)

    fun toggleShuffle() = audioPlayer.toggleShuffle()

    fun toggleRepeat() = audioPlayer.toggleRepeat()

    fun skipNextTrack() {
        val list = approvedTracks.value
        if (list.isEmpty()) return
        val current = playbackState.value.currentTrack
        val next = if (playbackState.value.shuffleEnabled && list.size > 1) {
            list.filter { it.id != current?.id }.random()
        } else {
            val idx = list.indexOfFirst { it.id == current?.id }
            list[(idx + 1).mod(list.size)]
        }
        playTrack(next)
    }

    fun skipPrevTrack() {
        val list = approvedTracks.value
        if (list.isEmpty()) return
        val current = playbackState.value.currentTrack
        val idx = list.indexOfFirst { it.id == current?.id }
        val prev = list[(idx - 1 + list.size).mod(list.size)]
        playTrack(prev)
    }

    fun toggleTrackFavorite(track: TrackItem) {
        viewModelScope.launch {
            val updated = track.copy(isFavorite = !track.isFavorite)
            repo.updateTrack(updated)
            audioPlayer.updateCurrentTrackMetadata(updated)
        }
    }

    fun setTrackApproved(track: TrackItem, approved: Boolean) {
        viewModelScope.launch { repo.updateTrack(track.copy(approved = approved)) }
    }

    fun addLocalAudioTrack(title: String, artist: String, uriString: String) {
        viewModelScope.launch {
            repo.addTrack(
                TrackItem(
                    title = title.trim().ifEmpty { "Local Audio" },
                    artist = artist.trim().ifEmpty { "My Device" },
                    album = "Local Library",
                    genre = "Local",
                    durationSec = 180,
                    localUri = uriString,
                    accentHex = 0xFF14B894,
                    approved = true,
                ),
            )
            postMessage("Added local song")
        }
    }

    fun addTrack(title: String, artist: String, genre: String) {
        viewModelScope.launch {
            repo.addTrack(
                TrackItem(
                    title = title.trim(),
                    artist = artist.trim().ifEmpty { "Studio Crew" },
                    album = "Approved Picks",
                    genre = genre.ifEmpty { "Upbeat" },
                    durationSec = 36,
                    bpm = 118,
                    melodyPreset = (0..5).random(),
                    accentHex = 0xFF3762FE,
                    approved = true,
                ),
            )
            postMessage("Track added")
        }
    }

    fun deleteTrack(track: TrackItem) {
        viewModelScope.launch {
            if (playbackState.value.currentTrack?.id == track.id) {
                audioPlayer.stop()
            }
            repo.deleteTrack(track)
        }
    }

    fun createPlaylist(name: String, trackIds: List<Long>) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repo.createPlaylist(name, trackIds)
            postMessage("Playlist created")
        }
    }

    fun addTrackToPlaylist(playlist: PlaylistItem, trackId: Long) {
        val current = playlist.trackIds().toMutableList()
        if (!current.contains(trackId)) {
            current.add(trackId)
            viewModelScope.launch {
                repo.updatePlaylist(playlist.copy(trackIdsCsv = current.joinToString(",")))
                postMessage("Added to ${playlist.name}")
            }
        }
    }

    fun deletePlaylist(playlist: PlaylistItem) {
        viewModelScope.launch { repo.deletePlaylist(playlist) }
    }

    // Games actions
    fun toggleGameFavorite(game: GameItem) {
        viewModelScope.launch { repo.updateGame(game.copy(isFavorite = !game.isFavorite)) }
    }

    fun updateGameHighScore(builtInKey: String, score: Int) {
        val game = allGames.value.firstOrNull { it.builtInKey == builtInKey } ?: return
        if (score > game.highScore) {
            viewModelScope.launch { repo.updateGame(game.copy(highScore = score)) }
        }
    }

    fun setGameApproved(game: GameItem, approved: Boolean) {
        viewModelScope.launch { repo.updateGame(game.copy(approved = approved)) }
    }

    fun addGame(title: String, subtitle: String, category: String, externalUrl: String?) {
        viewModelScope.launch {
            repo.addGame(
                GameItem(
                    title = title.trim(),
                    subtitle = subtitle.trim().ifEmpty { "Adult-approved activity" },
                    category = category.ifEmpty { "Web Approved" },
                    externalUrl = externalUrl?.trim()?.takeIf { it.isNotEmpty() },
                    accentHex = 0xFFFFB020,
                    approved = true,
                ),
            )
            postMessage("Game added")
        }
    }

    fun deleteGame(game: GameItem) {
        viewModelScope.launch { repo.deleteGame(game) }
    }

    // Creations
    fun saveDrawing(bitmap: Bitmap, title: String, folder: String) {
        viewModelScope.launch {
            repo.saveDrawingBitmap(bitmap, title, folder)
            refreshStorageStats()
            postMessage("Saved locally in $folder")
        }
    }

    fun saveRecordedVideo(filePath: String, title: String) {
        viewModelScope.launch {
            repo.saveRecordedVideoEntry(filePath, title)
            refreshStorageStats()
            postMessage("Video saved locally & added to Watch")
        }
    }

    fun createVideoOutputFile(): java.io.File {
        return java.io.File(repo.videosDir(), "clip_${System.currentTimeMillis()}.mp4")
    }

    fun toggleCreationShared(item: CreationItem) {
        if (!prefs.value.sharingAllowed && !item.sharedWithFriends) {
            postMessage("Sharing is turned off in Adult Controls")
            return
        }
        viewModelScope.launch {
            repo.updateCreation(item.copy(sharedWithFriends = !item.sharedWithFriends))
            postMessage(
                if (!item.sharedWithFriends) "Shared with approved friends" else "Set back to Private",
            )
        }
    }

    fun renameCreation(item: CreationItem, newTitle: String, newFolder: String) {
        viewModelScope.launch {
            repo.updateCreation(
                item.copy(
                    title = newTitle.trim().ifEmpty { item.title },
                    folder = newFolder.trim().ifEmpty { item.folder },
                ),
            )
        }
    }

    fun deleteCreation(item: CreationItem) {
        viewModelScope.launch {
            repo.deleteCreation(item)
            refreshStorageStats()
        }
    }

    // Websites
    fun addWebsite(title: String, domain: String, category: String, description: String) {
        val clean = com.example.data.PlaygroundRepository.normalizeDomain(domain)
        if (clean.isBlank()) return
        viewModelScope.launch {
            repo.addWebsite(
                WebsiteEntry(
                    title = title.trim().ifEmpty { clean },
                    domain = clean,
                    startUrl = "https://$clean",
                    category = category.ifEmpty { "Explore" },
                    description = description.trim().ifEmpty { "Approved safe site." },
                    accentHex = 0xFF3762FE,
                    approved = true,
                ),
            )
            postMessage("Website whitelisted")
        }
    }

    fun setWebsiteApproved(site: WebsiteEntry, approved: Boolean) {
        viewModelScope.launch { repo.updateWebsite(site.copy(approved = approved)) }
    }

    fun deleteWebsite(site: WebsiteEntry) {
        viewModelScope.launch { repo.deleteWebsite(site) }
    }

    fun submitWebsiteRequest(url: String, reason: String) {
        viewModelScope.launch {
            repo.submitWebsiteRequest(url, reason)
            postMessage("Request sent to Adult Controls!")
        }
    }

    fun resolveWebsiteRequest(req: WebsiteRequest, approve: Boolean) {
        viewModelScope.launch {
            repo.resolveWebsiteRequest(req, approve)
            postMessage(if (approve) "Approved ${req.requestedDomain}" else "Denied request")
        }
    }

    // Friends
    fun addFriend(name: String, relation: String, colorHex: Long, icon: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repo.addFriend(
                FriendEntry(
                    displayName = name.trim().take(20),
                    relationLabel = relation.trim().ifEmpty { "Friend" },
                    avatarColorHex = colorHex,
                    avatarIcon = icon,
                    approvedByAdult = true,
                    canViewShared = true,
                ),
            )
            postMessage("Added ${name.trim()}")
        }
    }

    fun toggleFriendCanView(friend: FriendEntry) {
        viewModelScope.launch { repo.updateFriend(friend.copy(canViewShared = !friend.canViewShared)) }
    }

    fun deleteFriend(friend: FriendEntry) {
        viewModelScope.launch { repo.deleteFriend(friend) }
    }

    // Profile, theme & room
    fun updateProfile(name: String, colorHex: Long, shape: String, icon: String, badge: String) {
        viewModelScope.launch {
            repo.updateProfile(name, colorHex, shape, icon, badge)
            postMessage("Profile updated!")
        }
    }

    fun setTheme(themeId: AppThemeId) {
        viewModelScope.launch { repo.setTheme(themeId) }
    }

    fun addRoomDecor(decorKey: String, label: String) {
        viewModelScope.launch {
            val offset = (roomDecor.value.size % 5) * 0.08f
            repo.addDecor(
                RoomDecorItem(
                    decorKey = decorKey,
                    label = label,
                    xFraction = (0.28f + offset).coerceIn(0.14f, 0.84f),
                    yFraction = (0.44f + (offset / 2f)).coerceIn(0.24f, 0.78f),
                ),
            )
        }
    }

    fun moveRoomDecor(item: RoomDecorItem, xFrac: Float, yFrac: Float) {
        viewModelScope.launch {
            repo.updateDecor(
                item.copy(
                    xFraction = xFrac.coerceIn(0.08f, 0.92f),
                    yFraction = yFrac.coerceIn(0.15f, 0.88f),
                ),
            )
        }
    }

    fun removeRoomDecor(item: RoomDecorItem) {
        viewModelScope.launch { repo.deleteDecor(item) }
    }

    // Adult Controls toggles
    fun setFriendsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repo.setFriendsEnabled(enabled)
            if (!enabled && _activeTab.value == PlaygroundTab.FRIENDS) {
                _activeTab.value = PlaygroundTab.MY_SPACE
            }
        }
    }

    fun setSharingAllowed(allowed: Boolean) {
        viewModelScope.launch { repo.setSharingAllowed(allowed) }
    }

    fun setDailyLimit(minutes: Int) {
        viewModelScope.launch { repo.setDailyLimit(minutes) }
    }

    fun resetUsageToday() {
        viewModelScope.launch {
            repo.resetUsageToday()
            postMessage("Today's timer reset")
        }
    }

    fun playGameCue(freqHz: Double, ms: Int = 180) = audioPlayer.playToneCue(freqHz, ms)

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }
}
