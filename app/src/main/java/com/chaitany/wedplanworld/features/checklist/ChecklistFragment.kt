package com.chaitany.wedplanworld.features.checklist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.chaitany.wedplanworld.databinding.FragmentChecklistBinding
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.chaitany.wedplanworld.data.entities.ChecklistEntity

class ChecklistFragment : Fragment() {
    
    private var _binding: FragmentChecklistBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: ChecklistViewModel
    private lateinit var checklistAdapter: ChecklistAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChecklistBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Initialize ViewModel
        viewModel = ViewModelProvider(this, ViewModelProvider.AndroidViewModelFactory.getInstance(requireActivity().application))
            .get(ChecklistViewModel::class.java)
        
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
    }
    
    private fun setupRecyclerView() {
        checklistAdapter = ChecklistAdapter(
            onItemChecked = { item, isChecked ->
                viewModel.toggleChecklistItem(item)
            },
            onItemClick = { item ->
                showEditTaskDialog(item)
            }
        )
        
        binding.checklistRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = checklistAdapter
        }
    }
    
    private fun setupClickListeners() {
        binding.addTaskFab.setOnClickListener {
            showAddTaskDialog()
        }
    }
    
    private fun observeViewModel() {
        viewModel.checklistItems.observe(viewLifecycleOwner) { items ->
            checklistAdapter.submitList(items)
            
            // Show/hide empty state
            if (items.isEmpty()) {
                binding.emptyStateLayout.visibility = View.VISIBLE
                binding.checklistRecyclerView.visibility = View.GONE
            } else {
                binding.emptyStateLayout.visibility = View.GONE
                binding.checklistRecyclerView.visibility = View.VISIBLE
            }
        }
        
        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
        
        viewModel.error.observe(viewLifecycleOwner) { errorMessage ->
            errorMessage?.let {
                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun showAddTaskDialog() {
        val dialog = AddTaskBottomSheetFragment { taskName ->
            viewModel.addChecklistItem(taskName, "Medium", "General")
        }
        dialog.show(parentFragmentManager, "AddTaskDialog")
    }
    
    private fun showEditTaskDialog(item: ChecklistEntity) {
        val dialog = AddTaskBottomSheetFragment(
            initialText = item.title,
            onTaskAdded = { taskName ->
                viewModel.updateChecklistItem(item.copy(title = taskName))
            }
        )
        dialog.show(parentFragmentManager, "EditTaskDialog")
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
