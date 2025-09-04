package com.chaitany.wedplanworld.features.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.chaitany.wedplanworld.R
import com.chaitany.wedplanworld.databinding.FragmentHomeBinding
import com.chaitany.wedplanworld.features.analytics.AnalyticsFragment
import com.chaitany.wedplanworld.features.budget.BudgetFragment
import com.chaitany.wedplanworld.features.checklist.ChecklistFragment
import com.chaitany.wedplanworld.features.checklist.ChecklistViewModel
import com.chaitany.wedplanworld.features.guests.GuestsViewModel
import com.chaitany.wedplanworld.features.venues.VenuesFragment

class HomeFragment : Fragment() {
    
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var checklistViewModel: ChecklistViewModel
    private lateinit var guestsViewModel: GuestsViewModel
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initializeViewModels()
        setupClickListeners()
        observeData()
    }
    
    private fun initializeViewModels() {
        val factory = ViewModelProvider.AndroidViewModelFactory.getInstance(requireActivity().application)
        checklistViewModel = ViewModelProvider(this, factory)[ChecklistViewModel::class.java]
        guestsViewModel = ViewModelProvider(this, factory)[GuestsViewModel::class.java]
    }
    
    private fun setupClickListeners() {
        binding.checklistCard.setOnClickListener {
            navigateToFragment(ChecklistFragment())
        }
        
        binding.budgetCard.setOnClickListener {
            navigateToFragment(BudgetFragment())
        }
        
        binding.venuesCard.setOnClickListener {
            navigateToFragment(VenuesFragment())
        }
        
        binding.analyticsCard.setOnClickListener {
            navigateToFragment(AnalyticsFragment())
        }
    }
    
    private fun observeData() {
        checklistViewModel.checklistItems.observe(viewLifecycleOwner) { items ->
            val completedTasks = items.count { it.isCompleted }
            val totalTasks = items.size
            val progressPercentage = if (totalTasks > 0) (completedTasks * 100) / totalTasks else 0
            
            binding.checklistProgress.text = "$completedTasks/$totalTasks"
            binding.checklistPercentage.text = "$progressPercentage%"
        }
        
        guestsViewModel.guests.observe(viewLifecycleOwner) { guests ->
            val acceptedGuests = guests.count { it.rsvpStatus == "Accepted" }
            binding.venueCount.text = "5 Available"
        }
    }
    
    private fun navigateToFragment(fragment: Fragment) {
        parentFragmentManager.beginTransaction()
            .setCustomAnimations(
                R.anim.slide_in_right,
                R.anim.slide_out_left,
                R.anim.slide_in_left,
                R.anim.slide_out_right
            )
            .replace(R.id.fragmentContainer, fragment)
            .addToBackStack(null)
            .commit()
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
