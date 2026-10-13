package com.error.your_flow.playback

import android.app.Application

class Musicapp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppGraph.init(this)
    }
}