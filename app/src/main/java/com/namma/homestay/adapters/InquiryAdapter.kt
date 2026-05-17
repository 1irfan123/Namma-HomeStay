package com.namma.homestay.adapters

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.namma.homestay.data.Inquiry
import com.namma.homestay.databinding.ItemInquiryBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InquiryAdapter : RecyclerView.Adapter<InquiryAdapter.InquiryViewHolder>() {
    private val items = mutableListOf<Inquiry>()
    private val dateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())

    fun submitList(newItems: List<Inquiry>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InquiryViewHolder {
        val binding = ItemInquiryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return InquiryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: InquiryViewHolder, position: Int) = holder.bind(items[position])

    override fun getItemCount() = items.size

    inner class InquiryViewHolder(private val binding: ItemInquiryBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Inquiry) {
            binding.nameText.text = item.travelerName
            binding.messageText.text = item.message
            binding.timeText.text = dateFormat.format(Date(item.timestamp))
            binding.callButton.setOnClickListener {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${item.phone}"))
                binding.root.context.startActivity(intent)
            }
        }
    }
}
