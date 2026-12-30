package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Database(
    entities = [
        VideoItem::class,
        TrackItem::class,
        PlaylistItem::class,
        GameItem::class,
        CreationItem::class,
        WebsiteEntry::class,
        WebsiteRequest::class,
        FriendEntry::class,
        RoomDecorItem::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class PlaygroundDatabase : RoomDatabase() {
    abstract fun videoDao(): VideoDao
    abstract fun trackDao(): TrackDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun gameDao(): GameDao
    abstract fun creationDao(): CreationDao
    abstract fun websiteDao(): WebsiteDao
    abstract fun websiteRequestDao(): WebsiteRequestDao
    abstract fun friendDao(): FriendDao
    abstract fun roomDecorDao(): RoomDecorDao

    companion object {
        @Volatile
        private var INSTANCE: PlaygroundDatabase? = null

        fun getInstance(context: Context): PlaygroundDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PlaygroundDatabase::class.java,
                    "big_kid_playground.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}

suspend fun seedDatabaseIfEmpty(db: PlaygroundDatabase) = withContext(Dispatchers.IO) {
    if (db.videoDao().count() == 0) {
        val seedVideos = listOf(
            VideoItem(
                title = "How Saturn Keeps Its Rings",
                creator = "Orbit Lab",
                category = "Space",
                durationLabel = "1:45",
                description = "Fly through shimmering ice boulders orbiting 88,000 miles wide in our solar system.",
                sourceType = "CURATED_DEMO",
                artworkKey = "watch_space",
                gradientStartHex = 0xFF151C5B,
                gradientEndHex = 0xFF3762FE,
            ),
            VideoItem(
                title = "Paper Glider Aerodynamics",
                creator = "Maker Studio",
                category = "DIY",
                durationLabel = "2:10",
                description = "Three crisp wing folds that turn one sheet of paper into a distance champion.",
                sourceType = "CURATED_DEMO",
                artworkKey = "",
                gradientStartHex = 0xFF0E6E5F,
                gradientEndHex = 0xFF14B894,
            ),
            VideoItem(
                title = "60-Second Beatbox Rhythm",
                creator = "Sound Crew",
                category = "Music",
                durationLabel = "1:08",
                description = "Learn the classic boots-and-cats groove and layer a hi-hat shuffle on top.",
                sourceType = "CURATED_DEMO",
                artworkKey = "music_waves",
                gradientStartHex = 0xFF1A1438,
                gradientEndHex = 0xFFFF5D73,
            ),
            VideoItem(
                title = "Deep Ocean Bioluminescence",
                creator = "Blue Reef",
                category = "Nature",
                durationLabel = "2:30",
                description = "Meet glowing lanternfish and neon jellyfish living in the midnight zone.",
                sourceType = "CURATED_DEMO",
                artworkKey = "",
                gradientStartHex = 0xFF0A2463,
                gradientEndHex = 0xFF18A999,
            ),
            VideoItem(
                title = "Pixel Art Shading Tips",
                creator = "GridCraft",
                category = "Art",
                durationLabel = "1:52",
                description = "Make flat sprites pop with simple top-left highlights and cool shadow ramps.",
                sourceType = "CURATED_DEMO",
                artworkKey = "game_island",
                gradientStartHex = 0xFF311B92,
                gradientEndHex = 0xFFFFB020,
            ),
            VideoItem(
                title = "LEGO Bridge Strength Test",
                creator = "Build Squad",
                category = "Science",
                durationLabel = "3:05",
                description = "Why triangles beat squares when engineers build bridges that hold heavy loads.",
                sourceType = "CURATED_DEMO",
                artworkKey = "",
                gradientStartHex = 0xFFC2410C,
                gradientEndHex = 0xFFFF7A59,
            ),
            VideoItem(
                title = "YouTube Kids: Coding Robots",
                creator = "Byte Buddies (Approved Link)",
                category = "Tech",
                durationLabel = "4:12",
                description = "Pre-approved YouTube Kids episode placeholder. External access opens only via adult whitelist.",
                sourceType = "YOUTUBE_KIDS_LINK",
                externalUrl = "https://www.youtubekids.com/",
                artworkKey = "",
                gradientStartHex = 0xFF1F2937,
                gradientEndHex = 0xFF3762FE,
            ),
        )
        seedVideos.forEach { db.videoDao().insert(it) }
    }

    if (db.trackDao().count() == 0) {
        val t1 = db.trackDao().insert(
            TrackItem(
                title = "Skyline Bounce",
                artist = "Nova Beats",
                album = "Morning Launch",
                genre = "Upbeat",
                durationSec = 36,
                bpm = 122,
                melodyPreset = 0,
                accentHex = 0xFF3762FE,
                isFavorite = true,
            ),
        )
        val t2 = db.trackDao().insert(
            TrackItem(
                title = "Cloud Arcade",
                artist = "Pixel Pulse",
                album = "Level One",
                genre = "Chiptune",
                durationSec = 32,
                bpm = 134,
                melodyPreset = 1,
                accentHex = 0xFF14B894,
            ),
        )
        val t3 = db.trackDao().insert(
            TrackItem(
                title = "Skatepark Sunset",
                artist = "Coral Wave",
                album = "Boardwalk Jams",
                genre = "Chill",
                durationSec = 40,
                bpm = 96,
                melodyPreset = 2,
                accentHex = 0xFFFF5D73,
            ),
        )
        db.trackDao().insert(
            TrackItem(
                title = "Comet Sprint",
                artist = "Orbit Lab",
                album = "Star Map",
                genre = "Electronic",
                durationSec = 30,
                bpm = 128,
                melodyPreset = 3,
                accentHex = 0xFF7B61FF,
            ),
        )
        db.trackDao().insert(
            TrackItem(
                title = "Rainy Window Sketch",
                artist = "Lo-Fi Fox",
                album = "Studio Hours",
                genre = "Focus",
                durationSec = 44,
                bpm = 84,
                melodyPreset = 4,
                accentHex = 0xFFFFB020,
            ),
        )
        db.trackDao().insert(
            TrackItem(
                title = "Neon Rollercoaster",
                artist = "Pixel Pulse",
                album = "Level One",
                genre = "Chiptune",
                durationSec = 34,
                bpm = 140,
                melodyPreset = 5,
                accentHex = 0xFF0EA5E9,
            ),
        )

        if (db.playlistDao().count() == 0) {
            db.playlistDao().insert(
                PlaylistItem(
                    name = "Build & Draw Mix",
                    trackIdsCsv = "$t1,$t3",
                    accentHex = 0xFF3762FE,
                ),
            )
            db.playlistDao().insert(
                PlaylistItem(
                    name = "High Energy Gaming",
                    trackIdsCsv = "$t2,$t1",
                    accentHex = 0xFF14B894,
                ),
            )
        }
    }

    if (db.gameDao().count() == 0) {
        val seedGames = listOf(
            GameItem(
                title = "Tile Match Blitz",
                subtitle = "Flip matching icon pairs as fast as you can",
                category = "Puzzle",
                builtInKey = "memory",
                artworkKey = "game_island",
                accentHex = 0xFF3762FE,
                isFavorite = true,
            ),
            GameItem(
                title = "Quick Math Pop",
                subtitle = "Beat the clock solving breezy number bursts",
                category = "Brain",
                builtInKey = "math",
                artworkKey = "",
                accentHex = 0xFFFF5D73,
            ),
            GameItem(
                title = "Color Echo",
                subtitle = "Repeat the growing glowing pad sequence",
                category = "Reflex",
                builtInKey = "pattern",
                artworkKey = "",
                accentHex = 0xFF14B894,
            ),
            GameItem(
                title = "Scratch Studio",
                subtitle = "Block coding games & interactive stories",
                category = "Web Approved",
                externalUrl = "https://scratch.mit.edu",
                artworkKey = "",
                accentHex = 0xFFFFB020,
            ),
            GameItem(
                title = "Nat Geo Kids Quiz",
                subtitle = "Animal & planet trivia adventures",
                category = "Web Approved",
                externalUrl = "https://kids.nationalgeographic.com",
                artworkKey = "watch_space",
                accentHex = 0xFF0EA5E9,
            ),
        )
        seedGames.forEach { db.gameDao().insert(it) }
    }

    if (db.websiteDao().count() == 0) {
        val seedSites = listOf(
            WebsiteEntry(
                title = "NASA Space Place",
                domain = "spaceplace.nasa.gov",
                startUrl = "https://spaceplace.nasa.gov",
                category = "Space",
                description = "Interactive missions, planets, and space crafts.",
                accentHex = 0xFF3762FE,
            ),
            WebsiteEntry(
                title = "National Geographic Kids",
                domain = "kids.nationalgeographic.com",
                startUrl = "https://kids.nationalgeographic.com",
                category = "Animals",
                description = "Wildlife facts, awesome quizzes, and nature photos.",
                accentHex = 0xFFFFB020,
            ),
            WebsiteEntry(
                title = "Scratch Coding",
                domain = "scratch.mit.edu",
                startUrl = "https://scratch.mit.edu",
                category = "Coding",
                description = "Create animations and games with visual blocks.",
                accentHex = 0xFFFF7A59,
            ),
            WebsiteEntry(
                title = "PBS Kids Games",
                domain = "pbskids.org",
                startUrl = "https://pbskids.org",
                category = "Science",
                description = "Safe learning adventures and design challenges.",
                accentHex = 0xFF14B894,
            ),
            WebsiteEntry(
                title = "Smithsonian Fun Stuff",
                domain = "www.si.edu",
                startUrl = "https://www.si.edu/kids",
                category = "History",
                description = "Museum artifacts, art discovery, and dinosaurs.",
                accentHex = 0xFF7B61FF,
            ),
        )
        seedSites.forEach { db.websiteDao().insert(it) }
    }

    if (db.friendDao().count() == 0) {
        val seedFriends = listOf(
            FriendEntry(
                displayName = "Maya R.",
                relationLabel = "School Friend",
                avatarColorHex = 0xFFFF5D73,
                avatarShape = "CIRCLE",
                avatarIcon = "palette",
                approvedByAdult = true,
                canViewShared = true,
                favoriteNote = "Loves pixel art & Space videos",
            ),
            FriendEntry(
                displayName = "Leo T.",
                relationLabel = "Cousin",
                avatarColorHex = 0xFF14B894,
                avatarShape = "ROUNDED",
                avatarIcon = "rocket",
                approvedByAdult = true,
                canViewShared = true,
                favoriteNote = "High score 240 in Tile Match",
            ),
            FriendEntry(
                displayName = "Sam K.",
                relationLabel = "Neighbor",
                avatarColorHex = 0xFFFFB020,
                avatarShape = "HEX",
                avatarIcon = "music",
                approvedByAdult = true,
                canViewShared = false,
                favoriteNote = "Makes synth beats in Music",
            ),
        )
        seedFriends.forEach { db.friendDao().insert(it) }
    }

    if (db.roomDecorDao().count() == 0) {
        val seedDecor = listOf(
            RoomDecorItem(decorKey = "plant", label = "Fern", xFraction = 0.2f, yFraction = 0.72f),
            RoomDecorItem(decorKey = "headphones", label = "Studio Cans", xFraction = 0.56f, yFraction = 0.62f),
            RoomDecorItem(decorKey = "trophy", label = "Puzzle Cup", xFraction = 0.78f, yFraction = 0.58f),
        )
        seedDecor.forEach { db.roomDecorDao().insert(it) }
    }
}
