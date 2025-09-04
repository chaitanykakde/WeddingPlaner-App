package com.chaitany.wedplanworld.features.guests

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.chaitany.wedplanworld.R
import com.chaitany.wedplanworld.databinding.ItemGuestBinding
import com.chaitany.wedplanworld.data.entities.GuestEntity

class GuestsAdapter(
    private val onStatusChanged: (GuestEntity, String) -> Unit
) : ListAdapter<GuestEntity, GuestsAdapter.GuestViewHolder>(GuestDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GuestViewHolder {
        val binding = ItemGuestBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return GuestViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: GuestViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class GuestViewHolder(
        private val binding: ItemGuestBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(guest: GuestEntity) {
            binding.guestNameTextView.text = guest.name
            
            // Update status icons
            updateStatusIcons(guest.rsvpStatus)
            
            // Set click listeners for status icons
            binding.invitedIcon.setOnClickListener {
                onStatusChanged(guest, "Pending")
            }
            
            binding.attendingIcon.setOnClickListener {
                onStatusChanged(guest, "Accepted")
            }
            
            binding.declinedIcon.setOnClickListener {
                onStatusChanged(guest, "Declined")
            }
        }
        
        private fun updateStatusIcons(status: String) {
            val context = binding.root.context
            
            // Reset all icons to default state
            binding.invitedIcon.setColorFilter(context.getColor(R.color.secondary_text))
            binding.attendingIcon.setColorFilter(context.getColor(R.color.secondary_text))
            binding.declinedIcon.setColorFilter(context.getColor(R.color.secondary_text))
            
            // Highlight the active status
            when (status) {
                "Pending" -> {
                    binding.invitedIcon.setColorFilter(context.getColor(R.color.primary_accent))
                }
                "Accepted" -> {
                    binding.attendingIcon.setColorFilter(context.getColor(R.color.success_color))
                }
                "Declined" -> {
                    binding.declinedIcon.setColorFilter(context.getColor(R.color.accent_alert))
                }
            }
        }
    }
    
    private class GuestDiffCallback : DiffUtil.ItemCallback<GuestEntity>() {
        override fun areItemsTheSame(oldItem: GuestEntity, newItem: GuestEntity): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: GuestEntity, newItem: GuestEntity): Boolean {
            return oldItem == newItem
        }
    }
}
