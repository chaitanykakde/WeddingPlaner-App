package com.chaitany.wedplanworld.features.venues

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.chaitany.wedplanworld.R
import com.chaitany.wedplanworld.databinding.ItemVenueBinding
import com.chaitany.wedplanworld.data.entities.VenueEntity

class VenuesAdapter(
    private val onVenueClick: (VenueEntity) -> Unit
) : ListAdapter<VenueEntity, VenuesAdapter.VenueViewHolder>(VenueDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VenueViewHolder {
        val binding = ItemVenueBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VenueViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: VenueViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class VenueViewHolder(
        private val binding: ItemVenueBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(venue: VenueEntity) {
            binding.venueNameTextView.text = venue.name
            binding.venueLocationTextView.text = venue.location
            binding.venueCapacityTextView.text = "${venue.capacity} guests"
            binding.venuePriceTextView.text = venue.priceRange
            binding.venueRatingBar.rating = venue.rating
            
            // Load venue image - simplified approach
            android.util.Log.d("VenuesAdapter", "Loading image for venue: ${venue.name}, imageUrl: ${venue.imageUrl}")
            
            val imageName = venue.imageUrl.replace(".jpeg", "")
            android.util.Log.d("VenuesAdapter", "Image name after processing: $imageName")
            
            val resourceId = when (imageName) {
                "v1" -> R.drawable.v1
                "v2" -> R.drawable.v2
                "v3" -> R.drawable.v3
                "v4" -> R.drawable.v4
                "v5" -> R.drawable.v5
                else -> {
                    android.util.Log.w("VenuesAdapter", "Unknown image name: $imageName, using placeholder")
                    R.drawable.placeholder_venue
                }
            }
            
            android.util.Log.d("VenuesAdapter", "Setting image resource ID: $resourceId")
            binding.venueImageView.setImageResource(resourceId)
            
            binding.root.setOnClickListener {
                onVenueClick(venue)
            }
        }
    }
    
    private class VenueDiffCallback : DiffUtil.ItemCallback<VenueEntity>() {
        override fun areItemsTheSame(oldItem: VenueEntity, newItem: VenueEntity): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: VenueEntity, newItem: VenueEntity): Boolean {
            return oldItem == newItem
        }
    }
}
