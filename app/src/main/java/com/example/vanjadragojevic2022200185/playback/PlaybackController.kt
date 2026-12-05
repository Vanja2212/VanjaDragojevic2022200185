package com.example.vanjadragojevic2022200185.playback

import com.example.vanjadragojevic2022200185.models.SongModel

/** Najmanji ugovor koji trebamo od audio plejera; ExoPlayer ga implementira u ExoPlayerEngine. */
interface AudioEngine {
    fun play(url: String)
    fun release()
}

/** Cuva broj slusanja pesme. */
interface PlayCounter {
    fun increment(songId: String)
}

/**
 * Upravlja zivotnim ciklusom plejera i trenutnom pesmom, bez ikakve veze sa Android-om.
 *
 * Ispravlja gresku iz prethodne verzije: posle odjave plejer je oslobodjen (release),
 * ali je objekat ostajao u polju pa sledece pustanje posle ponovne prijave nije moglo da radi.
 * [release] sada uvek brise i plejer i trenutnu pesmu.
 */
class PlaybackController(
    private val engineFactory: () -> AudioEngine,
    private val counter: PlayCounter,
) {
    var engine: AudioEngine? = null
        private set

    var currentSong: SongModel? = null
        private set

    /** @return true ako je pokrenuta nova pesma, false ako je ista vec aktivna ili nema adrese */
    fun start(song: SongModel): Boolean {
        if (song == currentSong || song.url.isBlank()) return false

        val player = engine ?: engineFactory().also { engine = it }
        currentSong = song
        counter.increment(song.id)
        player.play(song.url)
        return true
    }

    fun release() {
        engine?.release()
        engine = null
        currentSong = null
    }
}
