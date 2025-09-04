package com.chaitany.wedplanworld.features.countdown

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.chaitany.wedplanworld.utils.NotificationHelper
import com.chaitany.wedplanworld.utils.WeddingCountdownHelper

class CountdownViewModel(application: Application) : AndroidViewModel(application) {
    
    private val sharedPreferences = application.getSharedPreferences("wedding_prefs", Context.MODE_PRIVATE)
    private val context = application.applicationContext
    
    private val _weddingDate = MutableLiveData<Long>()
    val weddingDate: LiveData<Long> = _weddingDate
    
    private val _countdown = MutableLiveData<Any?>()
    val countdown: LiveData<Any?> = _countdown
    
    init {
        loadWeddingDate()
        NotificationHelper.createNotificationChannel(context)
    }
    
    private fun loadWeddingDate() {
        val savedDate = sharedPreferences.getLong("wedding_date", 0L)
        if (savedDate > 0) {
            _weddingDate.value = savedDate
            updateCountdown(savedDate)
        }
    }
    
    fun setWeddingDate(date: Long) {
        _weddingDate.value = date
        sharedPreferences.edit().putLong("wedding_date", date).apply()
        updateCountdown(date)
        
        // Schedule wedding countdown notifications
        NotificationHelper.scheduleWeddingCountdownReminders(context, date)
    }
    
    private fun updateCountdown(weddingDate: Long) {
        val countdownData = WeddingCountdownHelper.calculateCountdown(weddingDate)
        _countdown.value = countdownData
    }
    
    fun refreshCountdown() {
        _weddingDate.value?.let { date ->
            updateCountdown(date)
        }
    }
    
    fun clearWeddingDate() {
        _weddingDate.value = 0L
        _countdown.value = null
        sharedPreferences.edit().remove("wedding_date").apply()
        
        // Cancel all wedding notifications
        for (i in 1000..1006) {
            NotificationHelper.cancelNotification(context, i)
        }
    }
}
