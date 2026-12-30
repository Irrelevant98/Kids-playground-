package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoDao {
    @Query("SELECT * FROM videos ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<VideoItem>>

    @Query("SELECT * FROM videos WHERE approved = 1 ORDER BY createdAt DESC")
    fun observeApproved(): Flow<List<VideoItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: VideoItem): Long

    @Update
    suspend fun update(item: VideoItem)

    @Delete
    suspend fun delete(item: VideoItem)

    @Query("SELECT COUNT(*) FROM videos")
    suspend fun count(): Int
}

@Dao
interface TrackDao {
    @Query("SELECT * FROM tracks ORDER BY title ASC")
    fun observeAll(): Flow<List<TrackItem>>

    @Query("SELECT * FROM tracks WHERE approved = 1 ORDER BY id ASC")
    fun observeApproved(): Flow<List<TrackItem>>

    @Query("SELECT * FROM tracks WHERE lastPlayedAt > 0 ORDER BY lastPlayedAt DESC LIMIT 12")
    fun observeHistory(): Flow<List<TrackItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: TrackItem): Long

    @Update
    suspend fun update(item: TrackItem)

    @Delete
    suspend fun delete(item: TrackItem)

    @Query("SELECT COUNT(*) FROM tracks")
    suspend fun count(): Int
}

@Dao
interface PlaylistDao {
    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<PlaylistItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: PlaylistItem): Long

    @Update
    suspend fun update(item: PlaylistItem)

    @Delete
    suspend fun delete(item: PlaylistItem)

    @Query("SELECT COUNT(*) FROM playlists")
    suspend fun count(): Int
}

@Dao
interface GameDao {
    @Query("SELECT * FROM games ORDER BY id ASC")
    fun observeAll(): Flow<List<GameItem>>

    @Query("SELECT * FROM games WHERE approved = 1 ORDER BY id ASC")
    fun observeApproved(): Flow<List<GameItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: GameItem): Long

    @Update
    suspend fun update(item: GameItem)

    @Delete
    suspend fun delete(item: GameItem)

    @Query("SELECT COUNT(*) FROM games")
    suspend fun count(): Int
}

@Dao
interface CreationDao {
    @Query("SELECT * FROM creations ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<CreationItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CreationItem): Long

    @Update
    suspend fun update(item: CreationItem)

    @Delete
    suspend fun delete(item: CreationItem)
}

@Dao
interface WebsiteDao {
    @Query("SELECT * FROM websites ORDER BY title ASC")
    fun observeAll(): Flow<List<WebsiteEntry>>

    @Query("SELECT * FROM websites WHERE approved = 1 ORDER BY title ASC")
    fun observeApproved(): Flow<List<WebsiteEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: WebsiteEntry): Long

    @Update
    suspend fun update(item: WebsiteEntry)

    @Delete
    suspend fun delete(item: WebsiteEntry)

    @Query("SELECT COUNT(*) FROM websites")
    suspend fun count(): Int
}

@Dao
interface WebsiteRequestDao {
    @Query("SELECT * FROM website_requests ORDER BY requestedAt DESC")
    fun observeAll(): Flow<List<WebsiteRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: WebsiteRequest): Long

    @Update
    suspend fun update(item: WebsiteRequest)

    @Delete
    suspend fun delete(item: WebsiteRequest)
}

@Dao
interface FriendDao {
    @Query("SELECT * FROM friends ORDER BY displayName ASC")
    fun observeAll(): Flow<List<FriendEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: FriendEntry): Long

    @Update
    suspend fun update(item: FriendEntry)

    @Delete
    suspend fun delete(item: FriendEntry)

    @Query("SELECT COUNT(*) FROM friends")
    suspend fun count(): Int
}

@Dao
interface RoomDecorDao {
    @Query("SELECT * FROM room_decor ORDER BY id ASC")
    fun observeAll(): Flow<List<RoomDecorItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: RoomDecorItem): Long

    @Update
    suspend fun update(item: RoomDecorItem)

    @Delete
    suspend fun delete(item: RoomDecorItem)

    @Query("SELECT COUNT(*) FROM room_decor")
    suspend fun count(): Int
}
