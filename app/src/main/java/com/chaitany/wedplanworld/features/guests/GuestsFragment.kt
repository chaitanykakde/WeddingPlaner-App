package com.chaitany.wedplanworld.features.guests

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.chaitany.wedplanworld.databinding.FragmentGuestsBinding
import com.chaitany.wedplanworld.data.entities.GuestEntity

class GuestsFragment : Fragment() {
    
    private var _binding: FragmentGuestsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: GuestsViewModel
    private lateinit var guestsAdapter: GuestsAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGuestsBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Initialize ViewModel
        viewModel = ViewModelProvider(this, ViewModelProvider.AndroidViewModelFactory.getInstance(requireActivity().application))
            .get(GuestsViewModel::class.java)
        
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
    }
    
    private fun setupRecyclerView() {
        guestsAdapter = GuestsAdapter { guest, status ->
            viewModel.updateGuestStatus(guest, status)
        }
        
        binding.guestsRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = guestsAdapter
        }
    }
    
    private fun setupClickListeners() {
        binding.addGuestFab.setOnClickListener {
            showAddGuestDialog()
        }
    }
    
    private fun observeViewModel() {
        viewModel.guests.observe(viewLifecycleOwner) { guests ->
            guestsAdapter.submitList(guests)
            
            if (guests.isEmpty()) {
                binding.emptyStateLayout.visibility = View.VISIBLE
                binding.guestsRecyclerView.visibility = View.GONE
            } else {
                binding.emptyStateLayout.visibility = View.GONE
                binding.guestsRecyclerView.visibility = View.VISIBLE
            }
            
            updateGuestStats(guests)
        }
    }
    
    private fun updateGuestStats(guests: List<GuestEntity>) {
        val invited = guests.count { it.rsvpStatus == "Pending" }
        val attending = guests.count { it.rsvpStatus == "Accepted" }
        val declined = guests.count { it.rsvpStatus == "Declined" }
        
        binding.invitedCountTextView.text = invited.toString()
        binding.attendingCountTextView.text = attending.toString()
        binding.declinedCountTextView.text = declined.toString()
    }
    
    private fun showAddGuestDialog() {
        val dialog = AddGuestBottomSheetFragment { guestName ->
            viewModel.addGuest(guestName)
        }
        dialog.show(parentFragmentManager, "AddGuestDialog")
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
