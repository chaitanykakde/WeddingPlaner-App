package com.chaitany.wedplanworld.features.guests

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.chaitany.wedplanworld.databinding.FragmentAddGuestBottomSheetBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AddGuestBottomSheetFragment(
    private val onGuestAdded: (String) -> Unit
) : BottomSheetDialogFragment() {
    
    private var _binding: FragmentAddGuestBottomSheetBinding? = null
    private val binding get() = _binding!!
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddGuestBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupClickListeners()
        
        // Show keyboard
        binding.guestNameEditText.requestFocus()
    }
    
    private fun setupClickListeners() {
        binding.addButton.setOnClickListener {
            val guestName = binding.guestNameEditText.text.toString().trim()
            
            if (guestName.isEmpty()) {
                binding.guestNameInputLayout.error = "Please enter guest name"
                return@setOnClickListener
            }
            
            onGuestAdded(guestName)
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
