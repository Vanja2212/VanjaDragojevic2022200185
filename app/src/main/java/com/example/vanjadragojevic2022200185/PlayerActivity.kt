package com.example.vanjadragojevic2022200185

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.bumptech.glide.Glide
import com.example.vanjadragojevic2022200185.databinding.ActivityPlayerBinding
import com.example.vanjadragojevic2022200185.util.ImageLoader

class PlayerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPlayerBinding
    private lateinit var exoPlayer: ExoPlayer

    private val gifListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            binding.songGifImageView.visibility = if (isPlaying) View.VISIBLE else View.GONE
        }
    }

    @androidx.annotation.OptIn(UnstableApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        MyExoplayer.getCurrentSong()?.let { song ->
            binding.songTitleTextView.text = song.title
            binding.songSubtitleTextView.text = song.subtitle

            ImageLoader.loadCircle(binding.songCoverImageView, song.coverUrl)

            Glide.with(binding.songGifImageView)
                .load(R.drawable.media_playing)
                .circleCrop()
                .into(binding.songGifImageView)

            exoPlayer = MyExoplayer.getInstance() ?: run { finish(); return }
            binding.playerView.player = exoPlayer

            // Forsiraj prikaz kontrola
            binding.playerView.showController()

            // 🎵 Poveži gif sa player state-om
            setupGifAnimation()
        }
    }

    private fun setupGifAnimation() {
        exoPlayer.addListener(gifListener)
    }

    override fun onDestroy() {
        // Listener se uklanja da plejer (singleton) ne drzi referencu na unistenu aktivnost
        if (::exoPlayer.isInitialized) exoPlayer.removeListener(gifListener)
        super.onDestroy()
    }

    override fun onStop() {
        super.onStop()
        if (::exoPlayer.isInitialized) {
            exoPlayer.pause()
        }
    }
}

