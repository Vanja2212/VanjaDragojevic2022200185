package com.example.vanjadragojevic2022200185.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.vanjadragojevic2022200185.MyExoplayer
import com.example.vanjadragojevic2022200185.PlayerActivity
import com.example.vanjadragojevic2022200185.SongsListActivity.Companion.category
import com.example.vanjadragojevic2022200185.databinding.ActivitySongsListBinding
import com.example.vanjadragojevic2022200185.databinding.SectionSongListRecyclerRowBinding
import com.example.vanjadragojevic2022200185.databinding.SongListItemRecyclerRowBinding
import com.example.vanjadragojevic2022200185.util.ImageLoader
import com.example.vanjadragojevic2022200185.models.SongModel
import com.google.firebase.firestore.FirebaseFirestore

class SectionSongListAdapter(private val songIdList : List<String>) :
    RecyclerView.Adapter<SectionSongListAdapter.MyViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = SectionSongListRecyclerRowBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return MyViewHolder(binding)
    }


    override fun onBindViewHolder(
        holder: MyViewHolder,
        position: Int
    ) {
        holder.bindData(songIdList[position])
    }

    override fun getItemCount(): Int {
        return songIdList.size
    }

    class MyViewHolder(private val binding: SectionSongListRecyclerRowBinding) : RecyclerView.ViewHolder(binding.root){

        fun bindData(songId : String){
            FirebaseFirestore.getInstance().collection("songs")
                .document(songId).get()
                .addOnSuccessListener {
                    val song = it.toObject(SongModel ::class.java)
                    song?.apply {
                        binding.songTitleTextView.text = title
                        binding.songSubtitleTextView.text = subtitle
                        ImageLoader.loadRounded(binding.songCoverImageView, coverUrl)

                        binding.root.setOnClickListener {
                            MyExoplayer.startPlaying(binding.root.context,song)
                            it.context.startActivity(Intent(it.context, PlayerActivity::class.java))

                        }


                    }
                }

        }
    }
}