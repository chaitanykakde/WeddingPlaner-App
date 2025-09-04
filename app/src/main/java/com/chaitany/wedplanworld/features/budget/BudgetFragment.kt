package com.chaitany.wedplanworld.features.budget

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.chaitany.wedplanworld.R
import com.chaitany.wedplanworld.databinding.FragmentBudgetBinding
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.PercentFormatter

class BudgetFragment : Fragment() {
    
    private var _binding: FragmentBudgetBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: BudgetViewModel
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBudgetBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Initialize ViewModel
        viewModel = androidx.lifecycle.ViewModelProvider(this, androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(requireActivity().application))
            .get(BudgetViewModel::class.java)
        
        setupPieChart()
        setupBudgetInput()
        observeViewModel()
        
        viewModel.loadBudgetData()
    }
    
    private fun setupPieChart() {
        binding.budgetPieChart.apply {
            setUsePercentValues(true)
            description.isEnabled = false
            setExtraOffsets(5f, 10f, 5f, 5f)
            dragDecelerationFrictionCoef = 0.95f
            isDrawHoleEnabled = true
            setHoleColor(resources.getColor(R.color.primary_background, null))
            setTransparentCircleColor(resources.getColor(R.color.card_surface_background, null))
            setTransparentCircleAlpha(110)
            holeRadius = 58f
            transparentCircleRadius = 61f
            setDrawCenterText(true)
            rotationAngle = 0f
            isRotationEnabled = true
            isHighlightPerTapEnabled = true
            legend.isEnabled = false
        }
    }
    
    private fun setupBudgetInput() {
        binding.totalBudgetEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val budgetText = s.toString()
                if (budgetText.isNotEmpty()) {
                    try {
                        val budget = budgetText.toDouble()
                        viewModel.updateTotalBudget(budget)
                    } catch (e: NumberFormatException) {
                        // Handle invalid input
                    }
                }
            }
        })
    }
    
    private fun observeViewModel() {
        viewModel.budgetBreakdown.observe(viewLifecycleOwner) { breakdown ->
            updatePieChart(breakdown)
        }
        
        viewModel.totalBudget.observe(viewLifecycleOwner) { total ->
            binding.budgetPieChart.centerText = "Total\n$${String.format("%.0f", total)}"
        }
    }
    
    private fun updatePieChart(breakdown: List<BudgetCategory>) {
        val entries = breakdown.map { category ->
            PieEntry(category.percentage, category.name)
        }
        
        val dataSet = PieDataSet(entries, "Budget Breakdown").apply {
            setDrawIcons(false)
            sliceSpace = 3f
            iconsOffset = com.github.mikephil.charting.utils.MPPointF.getInstance(0f, 40f)
            selectionShift = 5f
            
            colors = listOf(
                resources.getColor(R.color.primary_accent, null),
                resources.getColor(R.color.accent_alert, null),
                resources.getColor(R.color.success_color, null),
                resources.getColor(R.color.secondary_text, null),
                resources.getColor(R.color.primary_accent_pressed, null)
            )
        }
        
        val data = PieData(dataSet).apply {
            setValueFormatter(PercentFormatter())
            setValueTextSize(11f)
            setValueTextColor(resources.getColor(R.color.card_surface_background, null))
        }
        
        binding.budgetPieChart.data = data
        binding.budgetPieChart.highlightValues(null)
        binding.budgetPieChart.animateY(1400, Easing.EaseInOutQuad)
        binding.budgetPieChart.invalidate()
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
