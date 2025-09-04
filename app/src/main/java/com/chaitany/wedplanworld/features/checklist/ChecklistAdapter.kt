package com.chaitany.wedplanworld.features.checklist

import android.animation.ObjectAnimator
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.chaitany.wedplanworld.R
import com.chaitany.wedplanworld.databinding.ItemChecklistBinding
import com.chaitany.wedplanworld.data.entities.ChecklistEntity

class ChecklistAdapter(
    private val onItemChecked: (ChecklistEntity, Boolean) -> Unit,
    private val onItemClick: (ChecklistEntity) -> Unit
) : ListAdapter<ChecklistEntity, ChecklistAdapter.ChecklistViewHolder>(ChecklistDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChecklistViewHolder {
        val binding = ItemChecklistBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ChecklistViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: ChecklistViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class ChecklistViewHolder(
        private val binding: ItemChecklistBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(item: ChecklistEntity) {
            binding.taskTitleTextView.text = item.title
            binding.taskCheckBox.isChecked = item.isCompleted
            
            // Apply strike-through and fade effect for completed items
            updateCompletionState(item.isCompleted)
            
            // Set click listeners
            binding.taskCheckBox.setOnCheckedChangeListener(null) // Clear previous listener
            binding.taskCheckBox.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked && !item.isCompleted) {
                    // Show confirmation dialog before marking as complete
                    androidx.appcompat.app.AlertDialog.Builder(binding.root.context)
                        .setTitle("Complete Task")
                        .setMessage("Are you sure you want to mark '${item.title}' as completed?")
                        .setPositiveButton("Yes") { _, _ ->
                            val updatedItem = item.copy(isCompleted = true)
                            onItemChecked(updatedItem, true)
                            updateCompletionState(true)
                        }
                        .setNegativeButton("Cancel") { _, _ ->
                            binding.taskCheckBox.isChecked = false
                        }
                        .show()
                } else if (!isChecked && item.isCompleted) {
                    val updatedItem = item.copy(isCompleted = false)
                    onItemChecked(updatedItem, false)
                    updateCompletionState(false)
                }
            }
            
            binding.root.setOnClickListener {
                onItemClick(item)
            }
            
            // Set priority indicator color and category
            val priorityColor = when (item.priority) {
                "High" -> binding.root.context.getColor(R.color.accent_alert)
                "Medium" -> binding.root.context.getColor(R.color.rose_gold)
                "Low" -> binding.root.context.getColor(R.color.dusty_rose)
                else -> binding.root.context.getColor(R.color.rose_gold)
            }
            binding.priorityIndicator.setBackgroundColor(priorityColor)
            
            // Show category if available
            if (item.category.isNotEmpty()) {
                binding.categoryTextView.text = item.category
                binding.categoryTextView.visibility = android.view.View.VISIBLE
            } else {
                binding.categoryTextView.visibility = android.view.View.GONE
            }
        }
        
        private fun updateCompletionState(isCompleted: Boolean) {
            if (isCompleted) {
                // Add strike-through and fade
                binding.taskTitleTextView.paintFlags = 
                    binding.taskTitleTextView.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.taskTitleTextView.alpha = 0.6f
                binding.root.alpha = 0.7f
            } else {
                // Remove strike-through and restore opacity
                binding.taskTitleTextView.paintFlags = 
                    binding.taskTitleTextView.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.taskTitleTextView.alpha = 1.0f
                binding.root.alpha = 1.0f
            }
            
            // Animate the change
            val animator = ObjectAnimator.ofFloat(
                binding.root, 
                "alpha", 
                binding.root.alpha, 
                if (isCompleted) 0.7f else 1.0f
            )
            animator.duration = 300
            animator.start()
        }
    }
    
    private class ChecklistDiffCallback : DiffUtil.ItemCallback<ChecklistEntity>() {
        override fun areItemsTheSame(oldItem: ChecklistEntity, newItem: ChecklistEntity): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: ChecklistEntity, newItem: ChecklistEntity): Boolean {
            return oldItem == newItem
        }
    }
}
