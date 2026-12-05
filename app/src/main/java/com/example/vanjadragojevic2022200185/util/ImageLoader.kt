package com.example.vanjadragojevic2022200185.util

import android.graphics.drawable.Drawable
import android.util.Log
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.RequestOptions
import com.bumptech.glide.request.target.Target
import com.example.vanjadragojevic2022200185.R
import com.example.vanjadragojevic2022200185.domain.ImageUrl

/**
 * Jedino mesto gde se ucitavaju slike (cover). Ranije je svaka aktivnost/adapter zvao Glide
 * bez placeholder-a i bez obrade greske, pa se neucitana slika videla kao prazno mesto
 * i nigde se nije videlo zasto. Sada: placeholder, ikonica greske i zapis u Logcat (tag "ImageLoader").
 */
object ImageLoader {

    private const val TAG = "ImageLoader"

    fun loadRounded(view: ImageView, rawUrl: String?, radiusPx: Int = 32) {
        load(view, rawUrl, circle = false, radiusPx = radiusPx)
    }

    fun loadCircle(view: ImageView, rawUrl: String?) {
        load(view, rawUrl, circle = true)
    }

    private fun load(view: ImageView, rawUrl: String?, circle: Boolean, radiusPx: Int = 32) {
        val url = ImageUrl.normalize(rawUrl)
        if (url == null) {
            Log.w(TAG, "Pesma/kategorija nema coverUrl u Firestore-u")
            view.setImageResource(R.drawable.ic_cover_error)
            return
        }

        var request = Glide.with(view)
            .load(url)
            .placeholder(R.drawable.ic_cover_placeholder)
            .error(R.drawable.ic_cover_error)
            .listener(object : RequestListener<Drawable> {
                override fun onLoadFailed(
                    e: GlideException?, model: Any?, target: Target<Drawable>, isFirstResource: Boolean,
                ): Boolean {
                    Log.w(TAG, "Slika se nije ucitala: $model", e)
                    return false
                }

                override fun onResourceReady(
                    resource: Drawable, model: Any, target: Target<Drawable>?,
                    dataSource: DataSource, isFirstResource: Boolean,
                ): Boolean = false
            })

        request = if (circle) request.circleCrop()
        else request.apply(RequestOptions().transform(RoundedCorners(radiusPx)))

        request.into(view)
    }
}
