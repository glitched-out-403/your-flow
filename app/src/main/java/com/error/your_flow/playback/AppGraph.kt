package com.error.your_flow.playback

import android.content.Context
import androidx.room.Room
import com.error.your_flow.data.AppDb
import com.error.your_flow.data.LibraryRepository
import com.error.your_flow.data.musicsource
import com.error.your_flow.playback.PlayerConnection
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import com.error.your_flow.data.YoutubeSource
import com.error.your_flow.data.`song-data`

object AppGraph {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    lateinit var app: Context
        private set
    lateinit var player: PlayerConnection
        private set
    lateinit var library: LibraryRepository
        private set
    var source: musicsource = YoutubeSource()
    fun init(context: Context) {
        app=context.applicationContext
        val db= Room.databaseBuilder(app, AppDb::class.java, "music.db").build()
        library = LibraryRepository(db.library())

        player = PlayerConnection(app).also { p ->
            p.onSongStarted= { `song-data` -> appScope.launch { library.logPlay(`song-data`) } }
        }
    }
}