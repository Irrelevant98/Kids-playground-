package com.example.data

import android.content.Context
import android.graphics.Bitmap
import com.example.ui.theme.AppThemeId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.URI

class PlaygroundRepository(
    private val context: Context,
    private val db: PlaygroundDatabase,
    private val prefsStore: UserPrefsStore,
) {
    val videos: Flow<List<VideoItem>> = db.videoDao().observeAll()
    val approvedVideos: Flow<List<VideoItem>> = db.videoDao().observeApproved()
    val tracks: Flow<List<TrackItem>> = db.trackDao().observeAll()
    val approvedTracks: Flow<List<TrackItem>> = db.trackDao().observeApproved()
    val trackHistory: Flow<List<TrackItem>> = db.trackDao().observeHistory()
    val playlists: Flow<List<PlaylistItem>> = db.playlistDao().observeAll()
    val games: Flow<List<GameItem>> = db.gameDao().observeAll()
    val approvedGames: Flow<List<GameItem>> = db.gameDao().observeApproved()
    val creations: Flow<List<CreationItem>> = db.creationDao().observeAll()
    val websites: Flow<List<WebsiteEntry>> = db.websiteDao().observeAll()
    val approvedWebsites: Flow<List<WebsiteEntry>> = db.websiteDao().observeApproved()
    val websiteRequests: Flow<List<WebsiteRequest>> = db.websiteRequestDao().observeAll()
    val friends: Flow<List<FriendEntry>> = db.friendDao().observeAll()
    val roomDecor: Flow<List<RoomDecorItem>> = db.roomDecorDao().observeAll()
    val prefs: Flow<PlaygroundPrefs> = prefsStore.prefs

    suspend fun ensureSeeded() = seedDatabaseIfEmpty(db)

    // Videos
    suspend fun updateVideo(video: VideoItem) = db.videoDao().update(video)
    suspend fun addVideo(video: VideoItem) = db.videoDao().insert(video)
    suspend fun deleteVideo(video: VideoItem) = db.videoDao().delete(video)

    // Music
    suspend fun updateTrack(track: TrackItem) = db.trackDao().update(track)
    suspend fun addTrack(track: TrackItem) = db.trackDao().insert(track)
    suspend fun deleteTrack(track: TrackItem) = db.trackDao().delete(track)
    suspend fun createPlaylist(name: String, initialTrackIds: List<Long>) =
        db.playlistDao().insert(
            PlaylistItem(
                name = name.trim().take(28),
                trackIdsCsv = initialTrackIds.joinToString(","),
            ),
        )
    suspend fun updatePlaylist(playlist: PlaylistItem) = db.playlistDao().update(playlist)
    suspend fun deletePlaylist(playlist: PlaylistItem) = db.playlistDao().delete(playlist)

    // Games
    suspend fun updateGame(game: GameItem) = db.gameDao().update(game)
    suspend fun addGame(game: GameItem) = db.gameDao().insert(game)
    suspend fun deleteGame(game: GameItem) = db.gameDao().delete(game)

    // Creations (local app-specific storage only, never auto-uploaded)
    fun creationsDir(): File = File(context.filesDir, "creations").apply { mkdirs() }
    fun videosDir(): File = File(context.filesDir, "recordings").apply { mkdirs() }

    suspend fun saveDrawingBitmap(bitmap: Bitmap, title: String, folder: String): CreationItem =
        withContext(Dispatchers.IO) {
            val file = File(creationsDir(), "art_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            val item = CreationItem(
                title = title.trim().ifEmpty { "My Artwork" },
                type = "DRAWING",
                filePath = file.absolutePath,
                folder = folder.ifEmpty { "My Projects" },
                sharedWithFriends = false,
            )
            val id = db.creationDao().insert(item)
            item.copy(id = id)
        }

    suspend fun saveRecordedVideoEntry(filePath: String, title: String): CreationItem {
        val item = CreationItem(
            title = title.trim().ifEmpty { "Studio Clip" },
            type = "VIDEO",
            filePath = filePath,
            folder = "Videos",
            sharedWithFriends = false,
        )
        val id = db.creationDao().insert(item)
        // Also make it appear in the kid's Watch library as a local video!
        db.videoDao().insert(
            VideoItem(
                title = item.title,
                creator = "Made by Me (Local)",
                category = "My Clips",
                durationLabel = "Clip",
                description = "Saved privately on this device. Never auto-uploaded.",
                sourceType = "LOCAL_RECORDED",
                localPath = filePath,
                artworkKey = "",
                gradientStartHex = 0xFF3762FE,
                gradientEndHex = 0xFFFF5D73,
                approved = true,
            ),
        )
        return item.copy(id = id)
    }

    suspend fun updateCreation(item: CreationItem) = db.creationDao().update(item)

    suspend fun deleteCreation(item: CreationItem) = withContext(Dispatchers.IO) {
        runCatching { File(item.filePath).delete() }
        db.creationDao().delete(item)
    }

    suspend fun computeLocalStorageBytes(): Pair<Long, Long> = withContext(Dispatchers.IO) {
        val artBytes = creationsDir().walkTopDown().filter { it.isFile }.sumOf { it.length() }
        val vidBytes = videosDir().walkTopDown().filter { it.isFile }.sumOf { it.length() }
        artBytes to vidBytes
    }

    // Websites & Requests
    suspend fun addWebsite(entry: WebsiteEntry) =
        db.websiteDao().insert(entry.copy(domain = normalizeDomain(entry.domain)))

    suspend fun updateWebsite(entry: WebsiteEntry) =
        db.websiteDao().update(entry.copy(domain = normalizeDomain(entry.domain)))

    suspend fun deleteWebsite(entry: WebsiteEntry) = db.websiteDao().delete(entry)

    suspend fun submitWebsiteRequest(url: String, reason: String) {
        val cleanDomain = normalizeDomain(url)
        if (cleanDomain.isBlank()) return
        db.websiteRequestDao().insert(
            WebsiteRequest(
                requestedDomain = cleanDomain,
                fullUrl = if (url.startsWith("http")) url else "https://$cleanDomain",
                reason = reason.trim().ifEmpty { "Asked from Explore" },
            ),
        )
    }

    suspend fun resolveWebsiteRequest(req: WebsiteRequest, approve: Boolean) {
        db.websiteRequestDao().update(req.copy(status = if (approve) "APPROVED" else "DENIED"))
        if (approve) {
            db.websiteDao().insert(
                WebsiteEntry(
                    title = req.requestedDomain.substringBefore(".").replaceFirstChar { it.uppercase() },
                    domain = req.requestedDomain,
                    startUrl = "https://${req.requestedDomain}",
                    category = "Approved",
                    description = "Added by adult approval.",
                    accentHex = 0xFF14B894,
                    approved = true,
                ),
            )
        }
    }

    suspend fun deleteWebsiteRequest(req: WebsiteRequest) = db.websiteRequestDao().delete(req)

    // Friends
    suspend fun addFriend(entry: FriendEntry) = db.friendDao().insert(entry)
    suspend fun updateFriend(entry: FriendEntry) = db.friendDao().update(entry)
    suspend fun deleteFriend(entry: FriendEntry) = db.friendDao().delete(entry)

    // Room decor
    suspend fun addDecor(item: RoomDecorItem) = db.roomDecorDao().insert(item)
    suspend fun updateDecor(item: RoomDecorItem) = db.roomDecorDao().update(item)
    suspend fun deleteDecor(item: RoomDecorItem) = db.roomDecorDao().delete(item)

    // Preferences
    suspend fun updateProfile(name: String, colorHex: Long, shape: String, icon: String, badge: String) =
        prefsStore.updateProfile(name, colorHex, shape, icon, badge)

    suspend fun setTheme(themeId: AppThemeId) = prefsStore.setTheme(themeId)
    suspend fun setFriendsEnabled(enabled: Boolean) = prefsStore.setFriendsEnabled(enabled)
    suspend fun setSharingAllowed(allowed: Boolean) = prefsStore.setSharingAllowed(allowed)
    suspend fun setDailyLimit(minutes: Int) = prefsStore.setDailyLimit(minutes)
    suspend fun incrementUsageMinute() = prefsStore.incrementUsageMinute()
    suspend fun resetUsageToday() = prefsStore.resetUsageToday()
    suspend fun setPin(newPin: String) = prefsStore.setPin(newPin)
    suspend fun addListeningSeconds(seconds: Long) = prefsStore.addListeningSeconds(seconds)

    companion object {
        fun normalizeDomain(raw: String): String {
            val trimmed = raw.trim().lowercase()
            if (trimmed.isEmpty()) return ""
            val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
                trimmed
            } else {
                "https://$trimmed"
            }
            return runCatching { URI(withScheme).host?.lowercase()?.removePrefix("www.") ?: "" }
                .getOrDefault(trimmed.substringBefore("/").removePrefix("www."))
        }

        fun isUrlWhitelisted(url: String?, allowedDomains: List<String>): Boolean {
            if (url.isNullOrBlank()) return false
            val scheme = runCatching { URI(url).scheme?.lowercase() }.getOrNull()
            if (scheme != "https" && scheme != "http") return false
            val host = runCatching { URI(url).host?.lowercase() }.getOrNull() ?: return false
            val cleanHost = host.removePrefix("www.")
            return allowedDomains.any { allowed ->
                val cleanAllowed = allowed.lowercase().removePrefix("www.")
                cleanHost == cleanAllowed || cleanHost.endsWith(".$cleanAllowed")
            }
        }
    }
}
