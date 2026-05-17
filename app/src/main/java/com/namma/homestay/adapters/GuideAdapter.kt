package com.namma.homestay.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.namma.homestay.R
import com.namma.homestay.data.LocalGuide
import com.namma.homestay.databinding.ItemGuideBinding

class GuideAdapter(private val onPlaceClick: (LocalGuide) -> Unit = {}) : RecyclerView.Adapter<GuideAdapter.GuideViewHolder>() {
    private val items = mutableListOf<LocalGuide>()

    fun submitList(newItems: List<LocalGuide>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GuideViewHolder {
        val binding = ItemGuideBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return GuideViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GuideViewHolder, position: Int) = holder.bind(items[position])

    override fun getItemCount() = items.size

    inner class GuideViewHolder(private val binding: ItemGuideBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: LocalGuide) {
            binding.placeNameText.text = item.placeName
            binding.categoryText.text = item.category
            binding.descriptionText.text = item.description
            binding.distanceText.text = item.distance
            binding.root.setOnClickListener { onPlaceClick(item) }
            Glide.with(binding.placeImage)
                .load(item.imageUrl)
                .placeholder(R.drawable.ic_guide)
                .into(binding.placeImage)
        }
    }
}
