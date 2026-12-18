package com.error.your_flow.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val album: String?,
    val artworkUrl: String?,
    val durationMs: Long,
    val streamUrl: String?,
    val liked: Boolean = false,
    val likedAt: Long? = null
)
@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)
@Entity(tableName = "playlist_songs", primaryKeys = ["playlistId", "songId"])
data class PlaylistSong(val playlistId: Long, val songId: String, val position: Int)

@Entity(tableName = "history")
data class HistoryEntry(
    @PrimaryKey(autoGenerate = true) val id: Long=0,
    val songId: String,
    val playedAt: Long
)
fun Song.toEntity() = SongEntity(id, title, artist, album, artworkUrl, durationMs, streamUrl)
fun SongEntity.toSong() = Song(id, title, artist, album, artworkUrl, durationMs, streamUrl)

@Dao
interface LibraryDao{
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfMissing(song: SongEntity)

    @Query("UPDATE songs SET liked= :liked, likedAt=:at WHERE id= :id")
    suspend fun setLiked(id: String, liked: Boolean, at: Long?)

    @Query("SELECT liked FROM songs WHERE id=:id")
    suspend fun likedNow(id: String): Boolean?
    @Query("SELECT liked FROM songs WHERE id=:id")
    fun isLiked(id: String): Flow<Boolean?>

    @Query("SELECT * FROM songs WHERE liked = 1 ORDER BY likedAt DESC")
    fun liked(): Flow<List<SongEntity>>

    @Insert
    suspend fun createPlaylist(p: PlaylistEntity): Long
    @Query("SELECT * FROM playlists ORDER BY name")
    fun playlists(): Flow<List<PlaylistEntity>>
    @Query("DELETE FROM playlists WHERE id= :id")
    suspend fun deletePlaylist(id: Long)
    @Query("DELETE FROM playlist_songs WHERE playlistId= :id")
    suspend fun clearPlaylist(id: Long)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToPlaylist(ps: PlaylistSong)
    @Query("DELETE FROM playlist_songs WHERE playlistId= :pid AND songId = :sid")
    suspend fun removeFromPlaylist(pid: Long, sid: String)
    @Query("SELECT COALESCE(MAX(position), -1) +1 FROM playlist_songs WHERE playlistId=:pid")
    suspend fun nextPosition(pid: Long): Int
    @Query(
        """SELECT s. * FROM songs s INNER JOIN playlist_songs ps ON s.id = ps.songId
            WHERE ps.playlistId=:pid ORDER BY ps.position"""
    )
    fun playlistSongs(pid: Long): Flow<List<SongEntity>>
    @Insert
    suspend fun addHistory(h: HistoryEntry)
    @Query(
        """SELECT s. * FROM songs s INNER JOIN
            (SELECT songId, MAX(playedAt) AS last FROM history GROUP BY songId) h
            ON s.id=h.songId ORDER BY h.last DESC LIMIT 30"""
    )
    fun recent(): Flow<List<SongEntity>>
}
@Database(
    entities = [SongEntity::class, PlaylistEntity::class, PlaylistSong::class, HistoryEntry::class],
    version = 1,
    exportSchema = false
)
abstract class AppDb : RoomDatabase() {
    abstract fun library(): LibraryDao
}