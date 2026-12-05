package com.example.vanjadragojevic2022200185.playback

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

class ExoPlayerEngine(context: Context) : AudioEngine {

    val player: ExoPlayer = ExoPlayer.Builder(context.applicationContext).build()

    override fun play(url: String) {
        player.setMediaItem(MediaItem.fromUri(url))
        player.prepare()
        player.play()
    }

    override fun release() {
        player.release()
    }
}
