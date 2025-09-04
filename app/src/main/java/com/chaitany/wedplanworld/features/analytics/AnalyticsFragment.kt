package com.chaitany.wedplanworld.features.analytics

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import com.chaitany.wedplanworld.R
import com.chaitany.wedplanworld.databinding.FragmentAnalyticsBinding
import com.chaitany.wedplanworld.features.budget.BudgetViewModel
import com.chaitany.wedplanworld.features.checklist.ChecklistViewModel
import com.chaitany.wedplanworld.features.countdown.CountdownViewModel
import com.chaitany.wedplanworld.features.guests.GuestsViewModel
import com.chaitany.wedplanworld.features.venues.VenuesViewModel
import com.chaitany.wedplanworld.utils.DataExportHelper
import com.chaitany.wedplanworld.utils.BackupRestoreHelper
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.PercentFormatter

class AnalyticsFragment : Fragment() {
    
    private var _binding: FragmentAnalyticsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var checklistViewModel: ChecklistViewModel
    private lateinit var guestsViewModel: GuestsViewModel
    private lateinit var venuesViewModel: VenuesViewModel
    private lateinit var budgetViewModel: BudgetViewModel
    private lateinit var countdownViewModel: CountdownViewModel
    
    private val restoreFileLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { restoreFromFile(it) }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAnalyticsBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initializeViewModels()
        setupCharts()
        setupClickListeners()
        observeData()
    }
    
    private fun initializeViewModels() {
        val factory = ViewModelProvider.AndroidViewModelFactory.getInstance(requireActivity().application)
        checklistViewModel = ViewModelProvider(this, factory)[ChecklistViewModel::class.java]
        guestsViewModel = ViewModelProvider(this, factory)[GuestsViewModel::class.java]
        venuesViewModel = ViewModelProvider(this, factory)[VenuesViewModel::class.java]
        budgetViewModel = ViewModelProvider(this)[BudgetViewModel::class.java]
        countdownViewModel = ViewModelProvider(this, factory)[CountdownViewModel::class.java]
    }
    
    private fun setupCharts() {
        // Setup Progress Chart
        binding.progressChart.apply {
            setUsePercentValues(true)
            description.isEnabled = false
            setExtraOffsets(5f, 10f, 5f, 5f)
            dragDecelerationFrictionCoef = 0.95f
            isDrawHoleEnabled = true
            setHoleColor(resources.getColor(R.color.primary_background, null))
            holeRadius = 58f
            transparentCircleRadius = 61f
            setDrawCenterText(true)
            rotationAngle = 0f
            isRotationEnabled = true
            isHighlightPerTapEnabled = true
            legend.isEnabled = false
        }
        
        // Setup RSVP Chart
        binding.rsvpChart.apply {
            setUsePercentValues(true)
            description.isEnabled = false
            setExtraOffsets(5f, 10f, 5f, 5f)
            dragDecelerationFrictionCoef = 0.95f
            isDrawHoleEnabled = true
            setHoleColor(resources.getColor(R.color.primary_background, null))
            holeRadius = 58f
            transparentCircleRadius = 61f
            setDrawCenterText(true)
            rotationAngle = 0f
            isRotationEnabled = true
            isHighlightPerTapEnabled = true
            legend.isEnabled = false
        }
    }
    
    private fun setupClickListeners() {
        binding.exportJsonButton.setOnClickListener {
            exportData("json")
        }
        
        binding.exportCsvButton.setOnClickListener {
            exportData("csv")
        }
        
        binding.generateReportButton.setOnClickListener {
            generateReport()
        }
        
        binding.backupButton.setOnClickListener {
            createBackup()
        }
        
        binding.restoreButton.setOnClickListener {
            selectRestoreFile()
        }
    }
    
    private fun observeData() {
        checklistViewModel.checklistItems.observe(viewLifecycleOwner) { items ->
            updateProgressChart(items)
            updateStats()
        }
        
        guestsViewModel.guests.observe(viewLifecycleOwner) { guests ->
            updateRsvpChart(guests)
            updateStats()
        }
        
        venuesViewModel.venues.observe(viewLifecycleOwner) {
            updateStats()
        }
        
        budgetViewModel.totalBudget.observe(viewLifecycleOwner) {
            updateStats()
        }
    }
    
    private fun updateProgressChart(items: List<com.chaitany.wedplanworld.data.entities.ChecklistEntity>) {
        val completed = items.count { it.isCompleted }
        val pending = items.size - completed
        
        if (items.isEmpty()) {
            binding.progressChart.clear()
            return
        }
        
        val entries = mutableListOf<PieEntry>()
        if (completed > 0) entries.add(PieEntry(completed.toFloat(), "Completed"))
        if (pending > 0) entries.add(PieEntry(pending.toFloat(), "Pending"))
        
        val dataSet = PieDataSet(entries, "Task Progress").apply {
            setDrawIcons(false)
            sliceSpace = 3f
            selectionShift = 5f
            colors = listOf(
                resources.getColor(R.color.success_color, null),
                resources.getColor(R.color.secondary_text, null)
            )
        }
        
        val data = PieData(dataSet).apply {
            setValueFormatter(PercentFormatter())
            setValueTextSize(11f)
            setValueTextColor(resources.getColor(R.color.white, null))
        }
        
        binding.progressChart.data = data
        binding.progressChart.centerText = "Tasks\n$completed/$${items.size}"
        binding.progressChart.animateY(1400, Easing.EaseInOutQuad)
        binding.progressChart.invalidate()
    }
    
    private fun updateRsvpChart(guests: List<com.chaitany.wedplanworld.data.entities.GuestEntity>) {
        val accepted = guests.count { it.rsvpStatus == "Accepted" }
        val pending = guests.count { it.rsvpStatus == "Pending" }
        val declined = guests.count { it.rsvpStatus == "Declined" }
        
        if (guests.isEmpty()) {
            binding.rsvpChart.clear()
            return
        }
        
        val entries = mutableListOf<PieEntry>()
        if (accepted > 0) entries.add(PieEntry(accepted.toFloat(), "Accepted"))
        if (pending > 0) entries.add(PieEntry(pending.toFloat(), "Pending"))
        if (declined > 0) entries.add(PieEntry(declined.toFloat(), "Declined"))
        
        val dataSet = PieDataSet(entries, "RSVP Status").apply {
            setDrawIcons(false)
            sliceSpace = 3f
            selectionShift = 5f
            colors = listOf(
                resources.getColor(R.color.success_color, null),
                resources.getColor(R.color.warning_color, null),
                resources.getColor(R.color.accent_alert, null)
            )
        }
        
        val data = PieData(dataSet).apply {
            setValueFormatter(PercentFormatter())
            setValueTextSize(11f)
            setValueTextColor(resources.getColor(R.color.white, null))
        }
        
        binding.rsvpChart.data = data
        binding.rsvpChart.centerText = "RSVPs\n$accepted/$${guests.size}"
        binding.rsvpChart.animateY(1400, Easing.EaseInOutQuad)
        binding.rsvpChart.invalidate()
    }
    
    private fun updateStats() {
        val checklistItems = checklistViewModel.checklistItems.value ?: emptyList()
        val guests = guestsViewModel.guests.value ?: emptyList()
        val venues = venuesViewModel.venues.value ?: emptyList()
        
        val completedTasks = checklistItems.count { it.isCompleted }
        val totalTasks = checklistItems.size
        val progressPercentage = if (totalTasks > 0) (completedTasks * 100) / totalTasks else 0
        
        val acceptedGuests = guests.count { it.rsvpStatus == "Accepted" }
        
        binding.apply {
            totalTasksText.text = totalTasks.toString()
            completedTasksText.text = completedTasks.toString()
            progressPercentageText.text = "$progressPercentage%"
            
            totalGuestsText.text = guests.size.toString()
            acceptedGuestsText.text = acceptedGuests.toString()
            
            // totalVenuesText.text = venues.size.toString()
        }
    }
    
    private fun exportData(format: String) {
        val checklistItems = checklistViewModel.checklistItems.value ?: emptyList()
        val guests = guestsViewModel.guests.value ?: emptyList()
        val venues = venuesViewModel.venues.value ?: emptyList()
        val weddingDate = countdownViewModel.weddingDate.value ?: 0L
        val totalBudget = budgetViewModel.totalBudget.value ?: 0.0
        
        val intent = when (format) {
            "json" -> DataExportHelper.exportToJson(
                requireContext(), checklistItems, guests, venues, weddingDate, totalBudget
            )
            "csv" -> DataExportHelper.exportToCsv(requireContext(), checklistItems, guests)
            else -> null
        }
        
        intent?.let {
            startActivity(Intent.createChooser(it, "Export Wedding Data"))
        } ?: run {
            Toast.makeText(requireContext(), "Export failed", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun generateReport() {
        val checklistItems = checklistViewModel.checklistItems.value ?: emptyList()
        val guests = guestsViewModel.guests.value ?: emptyList()
        val venues = venuesViewModel.venues.value ?: emptyList()
        val weddingDate = countdownViewModel.weddingDate.value ?: 0L
        val totalBudget = budgetViewModel.totalBudget.value ?: 0.0
        
        val report = DataExportHelper.generateWeddingReport(
            checklistItems, guests, venues, weddingDate, totalBudget
        )
        
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Wedding Planning Report")
            putExtra(Intent.EXTRA_TEXT, report)
        }
        
        startActivity(Intent.createChooser(intent, "Share Wedding Report"))
    }
    
    private fun createBackup() {
        lifecycleScope.launch {
            val intent = BackupRestoreHelper.createBackup(requireContext())
            intent?.let {
                startActivity(Intent.createChooser(it, "Save Wedding Backup"))
            } ?: run {
                Toast.makeText(requireContext(), "Backup creation failed", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun selectRestoreFile() {
        restoreFileLauncher.launch("application/json")
    }
    
    private fun restoreFromFile(uri: android.net.Uri) {
        lifecycleScope.launch {
            val success = BackupRestoreHelper.restoreFromBackup(requireContext(), uri)
            if (success) {
                Toast.makeText(requireContext(), "Backup restored successfully!", Toast.LENGTH_LONG).show()
                // Refresh all data
                observeData()
            } else {
                Toast.makeText(requireContext(), "Failed to restore backup", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
