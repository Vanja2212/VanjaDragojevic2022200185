package com.example.vanjadragojevic2022200185.adapter

import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.vanjadragojevic2022200185.SongsListActivity
import com.example.vanjadragojevic2022200185.databinding.CategoryItemRecyclerRowBinding
import com.example.vanjadragojevic2022200185.util.ImageLoader
import com.example.vanjadragojevic2022200185.models.CategoryModel

class CategoryAdapter (private val categoryList : List<CategoryModel>) :
    RecyclerView.Adapter<CategoryAdapter.MyViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MyViewHolder {
       val binding = CategoryItemRecyclerRowBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: MyViewHolder,
        position: Int
    ) {
       holder.bindData(categoryList[position])
    }

    override fun getItemCount(): Int {
        return categoryList.size
    }

    class MyViewHolder(private val binding : CategoryItemRecyclerRowBinding) :
        RecyclerView.ViewHolder(binding.root){
        fun bindData(category : CategoryModel) {
            binding.nameTextView.text = category.name
            ImageLoader.loadRounded(binding.coverImageView, category.coverUrl)

            //Pokretanje nove aktivnosti tj SONGS

            val context = binding.root.context
            binding.root.setOnClickListener {
                SongsListActivity.category = category
                context.startActivity(Intent(context, SongsListActivity ::class.java))
            }

        }
    }

}