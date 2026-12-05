package com.example.vanjadragojevic2022200185

import android.content.Context
import androidx.media3.exoplayer.ExoPlayer
import com.example.vanjadragojevic2022200185.models.SongModel
import com.example.vanjadragojevic2022200185.playback.ExoPlayerEngine
import com.example.vanjadragojevic2022200185.playback.FirestorePlayCounter
import com.example.vanjadragojevic2022200185.playback.PlaybackController

/**
 * Tanka fasada oko [PlaybackController]-a da ostatak aplikacije ostane isti.
 * Sva logika je u PlaybackController-u (testirana unit testovima).
 */
object MyExoplayer {

    private var appContext: Context? = null

    private val controller = PlaybackController(
        engineFactory = { ExoPlayerEngine(requireNotNull(appContext) { "startPlaying nije pozvan" }) },
        counter = FirestorePlayCounter(),
    )

    fun getCurrentSong(): SongModel? = controller.currentSong

    fun getInstance(): ExoPlayer? = (controller.engine as? ExoPlayerEngine)?.player

    fun startPlaying(context: Context, song: SongModel) {
        appContext = context.applicationContext
        controller.start(song)
    }

    /** Poziva se pri odjavi: oslobadja plejer i brise stanje, pa novo pustanje pravi svez plejer. */
    fun release() = controller.release()
}
