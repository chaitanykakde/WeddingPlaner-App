package com.chaitany.wedplanworld.features.guests

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.chaitany.wedplanworld.data.database.AppDatabase
import com.chaitany.wedplanworld.data.entities.GuestEntity
import com.chaitany.wedplanworld.data.repository.WedPlanRepository
import kotlinx.coroutines.launch

class GuestsViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: WedPlanRepository
    
    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading
    
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    
    val guests: LiveData<List<GuestEntity>>
    
    init {
        val database = AppDatabase.getDatabase(application)
        repository = WedPlanRepository(
            database.checklistDao(),
            database.venueDao(),
            database.guestDao()
        )
        guests = repository.getAllGuests()
        
        // Initialize with sample data if empty
        viewModelScope.launch {
            val count = repository.getGuestCount()
            if (count == 0) {
                createSampleGuests()
            }
        }
    }
    
    private fun createSampleGuests() {
        viewModelScope.launch {
            val sampleGuests = listOf(
                GuestEntity(name = "Rahul Sharma", rsvpStatus = "Accepted", phone = "+91 9876543210"),
                GuestEntity(name = "Priya Patel", rsvpStatus = "Accepted", phone = "+91 9876543211"),
                GuestEntity(name = "Amit Kumar", rsvpStatus = "Declined", phone = "+91 9876543212"),
                GuestEntity(name = "Sneha Gupta", rsvpStatus = "Pending", phone = "+91 9876543213"),
                GuestEntity(name = "Vikash Singh", rsvpStatus = "Accepted", phone = "+91 9876543214")
            )
            
            sampleGuests.forEach { guest ->
                repository.insertGuest(guest)
            }
        }
    }
    
    fun addGuest(name: String, phoneNumber: String = "") {
        viewModelScope.launch {
            try {
                val newGuest = GuestEntity(
                    name = name,
                    rsvpStatus = "Pending",
                    phone = phoneNumber
                )
                repository.insertGuest(newGuest)
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }
    
    fun updateGuestStatus(guest: GuestEntity, status: String) {
        viewModelScope.launch {
            try {
                repository.updateGuest(guest.copy(rsvpStatus = status))
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }
    
    fun deleteGuest(guest: GuestEntity) {
        viewModelScope.launch {
            try {
                repository.deleteGuest(guest)
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }
}
