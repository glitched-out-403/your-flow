package com.error.your_flow.playback

import android.content.Context
import com.error.your_flow.data.Fakemusicsource
import com.error.your_flow.data.musicsource
import com.error.your_flow.playback.PlayerConnection

object AppGraph{
    lateinit var app: Context
        private set
    lateinit var player: PlayerConnection
        private set

    var source: musicsource= Fakemusicsource()
    fun init(context: Context) {
        app= context.applicationContext
        player= PlayerConnection(app)
    }
}