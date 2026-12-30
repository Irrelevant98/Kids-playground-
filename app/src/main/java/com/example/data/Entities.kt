package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "videos")
data class VideoItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val creator: String,
    val category: String,
    val durationLabel: String,
    val description: String,
    val sourceType: String, // "CURATED_DEMO", "LOCAL_RECORDED", "YOUTUBE_KIDS_LINK"
    val localPath: String? = null,
    val externalUrl: String? = null,
    val artworkKey: String = "watch_space",
    val gradientStartHex: Long = 0xFF1A237E,
    val gradientEndHex: Long = 0xFF3762FE,
    val approved: Boolean = true,
    val isFavorite: Boolean = false,
    val isSaved: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "tracks")
data class TrackItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val artist: String,
    val album: String,
    val genre: String,
    val durationSec: Int,
    val bpm: Int = 112,
    val melodyPreset: Int = 0,
    val localUri: String? = null,
    val artworkKey: String = "music_waves",
    val accentHex: Long = 0xFF3762FE,
    val approved: Boolean = true,
    val isFavorite: Boolean = false,
    val playCount: Int = 0,
    val lastPlayedAt: Long = 0L,
)

@Entity(tableName = "playlists")
data class PlaylistItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val trackIdsCsv: String = "",
    val accentHex: Long = 0xFF3762FE,
    val createdAt: Long = System.currentTimeMillis(),
) {
    fun trackIds(): List<Long> =
        trackIdsCsv.split(",").mapNotNull { it.trim().toLongOrNull() }
}

@Entity(tableName = "games")
data class GameItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subtitle: String,
    val category: String,
    val builtInKey: String? = null, // "memory", "math", "pattern"
    val externalUrl: String? = null,
    val artworkKey: String = "game_island",
    val accentHex: Long = 0xFF14B894,
    val approved: Boolean = true,
    val isFavorite: Boolean = false,
    val highScore: Int = 0,
)

@Entity(tableName = "creations")
data class CreationItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: String, // "DRAWING", "VIDEO"
    val filePath: String,
    val folder: String = "My Projects",
    val sharedWithFriends: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "websites")
data class WebsiteEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val domain: String, // normalized lowercase host e.g. "kids.nationalgeographic.com"
    val startUrl: String,
    val category: String,
    val description: String,
    val accentHex: Long = 0xFF3762FE,
    val approved: Boolean = true,
)

@Entity(tableName = "website_requests")
data class WebsiteRequest(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val requestedDomain: String,
    val fullUrl: String,
    val reason: String,
    val status: String = "PENDING", // "PENDING", "APPROVED", "DENIED"
    val requestedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "friends")
data class FriendEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val displayName: String,
    val relationLabel: String, // e.g. "Classmate", "Cousin"
    val avatarColorHex: Long = 0xFFFF5D73,
    val avatarShape: String = "HEX",
    val avatarIcon: String = "bolt",
    val approvedByAdult: Boolean = true,
    val canViewShared: Boolean = true,
    val favoriteNote: String = "",
)

@Entity(tableName = "room_decor")
data class RoomDecorItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val decorKey: String, // "poster_space", "synth", "lamp", "plant", "skateboard", "trophy", "guitar", "globe", "headphones", "camera"
    val label: String,
    val xFraction: Float, // 0.08..0.92
    val yFraction: Float, // 0.14..0.88
    val scale: Float = 1f,
)
