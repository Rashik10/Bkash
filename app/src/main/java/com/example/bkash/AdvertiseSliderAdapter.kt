package com.example.bkash

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView

class AdvertiseSliderAdapter(private val images: List<Int>) :
    RecyclerView.Adapter<AdvertiseSliderAdapter.AdvertiseViewHolder>() {

    inner class AdvertiseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val image: ImageView = itemView.findViewById(R.id.advertise_image)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdvertiseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_advertise_slider, parent, false)
        return AdvertiseViewHolder(view)
    }

    override fun onBindViewHolder(holder: AdvertiseViewHolder, position: Int) {
        holder.image.setImageResource(images[position])
    }

    override fun getItemCount(): Int = images.size
}

