package com.chaitany.wedplanworld.features.gallery.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.chaitany.wedplanworld.R
import com.chaitany.wedplanworld.data.entities.PhotoEntity
import com.chaitany.wedplanworld.databinding.ItemPhotoBinding

class PhotoAdapter(
    private val onPhotoClick: (PhotoEntity) -> Unit,
    private val onPhotoDelete: (PhotoEntity) -> Unit
) : ListAdapter<PhotoEntity, PhotoAdapter.PhotoViewHolder>(PhotoDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhotoViewHolder {
        val binding = ItemPhotoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PhotoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PhotoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PhotoViewHolder(
        private val binding: ItemPhotoBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(photo: PhotoEntity) {
            binding.apply {
                photoTitle.text = photo.title
                photoCategory.text = photo.category
                
                // Load image with Glide
                Glide.with(photoImageView.context)
                    .load(photo.uri)
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_image_error)
                    .transform(RoundedCorners(16))
                    .into(photoImageView)
                
                // Set favorite icon
                favoriteIcon.setImageResource(
                    if (photo.isFavorite) R.drawable.ic_favorite_filled
                    else R.drawable.ic_favorite_outline
                )
                
                // Click listeners
                root.setOnClickListener {
                    onPhotoClick(photo)
                }
                
                favoriteIcon.setOnClickListener {
                    // Toggle favorite status
                    val newFavoriteStatus = !photo.isFavorite
                    favoriteIcon.setImageResource(
                        if (newFavoriteStatus) R.drawable.ic_favorite_filled
                        else R.drawable.ic_favorite_outline
                    )
                }
                
                deleteIcon.setOnClickListener {
                    onPhotoDelete(photo)
                }
            }
        }
    }

    class PhotoDiffCallback : DiffUtil.ItemCallback<PhotoEntity>() {
        override fun areItemsTheSame(oldItem: PhotoEntity, newItem: PhotoEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: PhotoEntity, newItem: PhotoEntity): Boolean {
            return oldItem == newItem
        }
    }
}
