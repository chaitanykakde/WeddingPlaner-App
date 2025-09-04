package com.chaitany.wedplanworld.features.venues

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.chaitany.wedplanworld.databinding.FragmentVenuesBinding

class VenuesFragment : Fragment() {
    
    private var _binding: FragmentVenuesBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: VenuesViewModel
    private lateinit var venuesAdapter: VenuesAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVenuesBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Initialize ViewModel
        viewModel = ViewModelProvider(this, ViewModelProvider.AndroidViewModelFactory.getInstance(requireActivity().application))
            .get(VenuesViewModel::class.java)
        
        setupRecyclerView()
        setupFilters()
        observeViewModel()
    }
    
    private fun setupRecyclerView() {
        venuesAdapter = VenuesAdapter { venue ->
            // Navigate to venue details with shared element transition
            // This would typically use Navigation Component
        }
        
        binding.venuesRecyclerView.apply {
            layoutManager = androidx.recyclerview.widget.LinearLayoutManager(requireContext())
            adapter = venuesAdapter
            setHasFixedSize(true)
        }
    }
    
    private fun setupFilters() {
        binding.budgetFilterChip.setOnClickListener {
            showBudgetFilterDialog()
        }
        
        binding.capacityFilterChip.setOnClickListener {
            showCapacityFilterDialog()
        }
        
        binding.clearFiltersButton.setOnClickListener {
            viewModel.clearFilters()
            binding.budgetFilterChip.text = "Budget"
            binding.capacityFilterChip.text = "Capacity"
        }
    }
    
    private fun showBudgetFilterDialog() {
        val budgetRanges = arrayOf(
            "Under ₹10,000" to (0 to 10000),
            "₹10,000 - ₹15,000" to (10000 to 15000),
            "₹15,000 - ₹20,000" to (15000 to 20000),
            "₹20,000 - ₹30,000" to (20000 to 30000),
            "Above ₹30,000" to (30000 to 100000)
        )
        
        val items = budgetRanges.map { it.first }.toTypedArray()
        
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Select Budget Range")
            .setItems(items) { _, which ->
                val selectedRange = budgetRanges[which].second
                viewModel.filterByBudget(selectedRange.first, selectedRange.second)
                binding.budgetFilterChip.text = items[which]
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showCapacityFilterDialog() {
        val capacityOptions = arrayOf(
            "50+ guests" to 50,
            "100+ guests" to 100,
            "200+ guests" to 200,
            "300+ guests" to 300,
            "500+ guests" to 500,
            "800+ guests" to 800
        )
        
        val items = capacityOptions.map { it.first }.toTypedArray()
        
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Select Minimum Capacity")
            .setItems(items) { _, which ->
                val selectedCapacity = capacityOptions[which].second
                viewModel.filterByCapacity(selectedCapacity)
                binding.capacityFilterChip.text = items[which]
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun observeViewModel() {
        // Load sample venues when fragment starts
        viewModel.loadSampleVenues()
        
        viewModel.filteredVenues.observe(viewLifecycleOwner) { venues ->
            venuesAdapter.submitList(venues)
            
            if (venues.isEmpty()) {
                binding.emptyStateLayout.visibility = View.VISIBLE
                binding.venuesRecyclerView.visibility = View.GONE
            } else {
                binding.emptyStateLayout.visibility = View.GONE
                binding.venuesRecyclerView.visibility = View.VISIBLE
            }
        }
        
        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
