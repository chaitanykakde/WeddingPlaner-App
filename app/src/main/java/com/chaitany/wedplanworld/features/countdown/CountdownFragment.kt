package com.chaitany.wedplanworld.features.countdown

import android.app.DatePickerDialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.chaitany.wedplanworld.databinding.FragmentCountdownBinding
import com.chaitany.wedplanworld.utils.WeddingCountdownHelper
import java.util.*

class CountdownFragment : Fragment() {
    
    private var _binding: FragmentCountdownBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: CountdownViewModel by viewModels()
    private val handler = Handler(Looper.getMainLooper())
    private var countdownRunnable: Runnable? = null
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCountdownBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupClickListeners()
        observeViewModel()
        startCountdownTimer()
    }
    
    private fun setupClickListeners() {
        binding.setWeddingDateButton.setOnClickListener {
            showDatePicker()
        }
    }
    
    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val currentDate = viewModel.weddingDate.value
        
        if (currentDate != null && currentDate > 0) {
            calendar.timeInMillis = currentDate
        }
        
        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                val selectedCalendar = Calendar.getInstance()
                selectedCalendar.set(year, month, dayOfMonth, 12, 0, 0)
                viewModel.setWeddingDate(selectedCalendar.timeInMillis)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        
        // Set minimum date to today
        datePickerDialog.datePicker.minDate = System.currentTimeMillis()
        datePickerDialog.show()
    }
    
    private fun observeViewModel() {
        viewModel.weddingDate.observe(viewLifecycleOwner) { dateMillis ->
            if (dateMillis > 0) {
                binding.weddingDateText.text = WeddingCountdownHelper.formatWeddingDate(dateMillis)
                binding.setWeddingDateButton.text = "Change Wedding Date"
                updateCountdown()
            } else {
                binding.weddingDateText.text = "Set your wedding date to see countdown"
                binding.setWeddingDateButton.text = "Set Wedding Date"
                clearCountdown()
            }
        }
    }
    
    private fun startCountdownTimer() {
        countdownRunnable = object : Runnable {
            override fun run() {
                updateCountdown()
                handler.postDelayed(this, 1000) // Update every second
            }
        }
        handler.post(countdownRunnable!!)
    }
    
    private fun updateCountdown() {
        val weddingDate = viewModel.weddingDate.value ?: return
        if (weddingDate <= 0) return
        
        val countdown = WeddingCountdownHelper.calculateCountdown(weddingDate)
        
        if (countdown.isWeddingPassed) {
            binding.apply {
                daysText.text = "0"
                hoursText.text = "0"
                minutesText.text = "0"
                secondsText.text = "0"
                phaseText.text = "Congratulations! 🎉"
                phaseDescription.text = "Your wedding day has arrived or passed!"
            }
        } else {
            binding.apply {
                daysText.text = countdown.days.toString()
                hoursText.text = countdown.hours.toString()
                minutesText.text = countdown.minutes.toString()
                secondsText.text = countdown.seconds.toString()
                
                val phase = WeddingCountdownHelper.getWeddingPhase(countdown.days)
                phaseText.text = phase
                
                val tasks = WeddingCountdownHelper.getTasksForPhase(countdown.days)
                phaseDescription.text = "Focus on: ${tasks.joinToString(", ")}"
            }
        }
    }
    
    private fun clearCountdown() {
        binding.apply {
            daysText.text = "--"
            hoursText.text = "--"
            minutesText.text = "--"
            secondsText.text = "--"
            phaseText.text = "Set your wedding date"
            phaseDescription.text = "Get started with your wedding planning journey!"
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        countdownRunnable?.let { handler.removeCallbacks(it) }
        _binding = null
    }
}
