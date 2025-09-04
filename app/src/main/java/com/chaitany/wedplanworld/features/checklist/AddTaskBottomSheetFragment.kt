package com.chaitany.wedplanworld.features.checklist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.chaitany.wedplanworld.databinding.FragmentAddTaskBottomSheetBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AddTaskBottomSheetFragment(
    private val initialText: String = "",
    private val onTaskAdded: (String) -> Unit
) : BottomSheetDialogFragment() {
    
    private var _binding: FragmentAddTaskBottomSheetBinding? = null
    private val binding get() = _binding!!
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddTaskBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Set initial text if editing
        if (initialText.isNotEmpty()) {
            binding.taskNameEditText.setText(initialText)
            binding.taskNameEditText.selectAll()
        }
        
        setupClickListeners()
        
        // Show keyboard
        binding.taskNameEditText.requestFocus()
    }
    
    private fun setupClickListeners() {
        binding.addButton.setOnClickListener {
            val taskName = binding.taskNameEditText.text.toString().trim()
            
            if (taskName.isEmpty()) {
                binding.taskNameInputLayout.error = "Please enter task name"
                return@setOnClickListener
            }
            
            onTaskAdded(taskName)
            dismiss()
        }
        
        binding.cancelButton.setOnClickListener {
            dismiss()
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
