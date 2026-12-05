package com.example.vanjadragojevic2022200185.playback

import com.example.vanjadragojevic2022200185.models.SongModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeEngine : AudioEngine {
    val played = mutableListOf<String>()
    var released = false

    override fun play(url: String) {
        check(!released) { "play() na oslobodjenom plejeru" }   // ovako bi puklo pravo ExoPlayer
        played += url
    }

    override fun release() {
        released = true
    }
}

private class FakeCounter : PlayCounter {
    val incremented = mutableListOf<String>()
    override fun increment(songId: String) {
        incremented += songId
    }
}

class PlaybackControllerTest {

    private lateinit var engines: MutableList<FakeEngine>
    private lateinit var counter: FakeCounter
    private lateinit var controller: PlaybackController

    private val songA = SongModel("a", "Song A", "Artist", "https://x/a.mp3", "https://x/a.jpg")
    private val songB = SongModel("b", "Song B", "Artist", "https://x/b.mp3", "https://x/b.jpg")

    @Before
    fun setUp() {
        engines = mutableListOf()
        counter = FakeCounter()
        controller = PlaybackController({ FakeEngine().also { engines += it } }, counter)
    }

    @Test
    fun start_playsSongAndCountsOnce() {
        assertTrue(controller.start(songA))

        assertEquals(listOf("https://x/a.mp3"), engines.single().played)
        assertEquals(listOf("a"), counter.incremented)
        assertEquals(songA, controller.currentSong)
    }

    @Test
    fun start_sameSongAgain_doesNotRestartOrRecount() {
        controller.start(songA)

        assertFalse(controller.start(songA))

        assertEquals(1, engines.single().played.size)
        assertEquals(listOf("a"), counter.incremented)
    }

    @Test
    fun start_differentSong_reusesEngineAndCountsBoth() {
        controller.start(songA)
        controller.start(songB)

        assertEquals(1, engines.size)
        assertEquals(listOf("https://x/a.mp3", "https://x/b.mp3"), engines.single().played)
        assertEquals(listOf("a", "b"), counter.incremented)
    }

    @Test
    fun start_songWithoutUrl_isIgnored() {
        assertFalse(controller.start(songA.copy(url = " ")))

        assertTrue(engines.isEmpty())
        assertTrue(counter.incremented.isEmpty())
        assertNull(controller.currentSong)
    }

    @Test
    fun release_releasesEngineAndClearsState() {
        controller.start(songA)
        val engine = engines.single()

        controller.release()

        assertTrue(engine.released)
        assertNull(controller.engine)
        assertNull(controller.currentSong)
    }

    /** Regresija za gresku pri odjavi: posle logout-a i ponovne prijave pustanje mora da radi. */
    @Test
    fun afterRelease_playingAgainCreatesFreshEngine_evenForSameSong() {
        controller.start(songA)
        val first = engines.single()

        controller.release()                      // logout()
        val started = controller.start(songA)     // nova prijava, ista pesma

        assertTrue(started)
        assertEquals(2, engines.size)
        assertNotSame(first, controller.engine)
        assertSame(engines[1], controller.engine)
        assertEquals(listOf("https://x/a.mp3"), engines[1].played)
    }

    @Test
    fun release_withoutEngine_doesNotCrash() {
        controller.release()
        controller.release()

        assertNull(controller.engine)
    }
}
