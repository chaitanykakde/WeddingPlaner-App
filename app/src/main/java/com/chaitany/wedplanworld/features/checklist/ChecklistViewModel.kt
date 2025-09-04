package com.chaitany.wedplanworld.features.checklist

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.chaitany.wedplanworld.data.database.AppDatabase
import com.chaitany.wedplanworld.data.entities.ChecklistEntity
import com.chaitany.wedplanworld.data.repository.WedPlanRepository
import kotlinx.coroutines.launch

class ChecklistViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: WedPlanRepository
    
    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading
    
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    
    val checklistItems: LiveData<List<ChecklistEntity>>
    
    init {
        val database = AppDatabase.getDatabase(application)
        repository = WedPlanRepository(
            database.checklistDao(),
            database.venueDao(),
            database.guestDao()
        )
        checklistItems = repository.getAllChecklistItems()
        
        // Initialize with sample data if empty
        viewModelScope.launch {
            val count = repository.getChecklistItemCount()
            if (count == 0) {
                createSampleWeddingChecklist()
            }
        }
    }
    
    // No need for loadChecklistItems as LiveData automatically observes changes
    
    private fun createSampleWeddingChecklist() {
        viewModelScope.launch {
            val sampleTasks = listOf(
                ChecklistEntity(title = "Book Wedding Venue", isCompleted = false, priority = "High", category = "Venue"),
                ChecklistEntity(title = "Hire Wedding Photographer", isCompleted = false, priority = "High", category = "Photography"),
                ChecklistEntity(title = "Book Catering Services", isCompleted = false, priority = "High", category = "Catering"),
                ChecklistEntity(title = "Plan Mehendi Ceremony", isCompleted = false, priority = "Medium", category = "Ceremonies"),
                ChecklistEntity(title = "Organize Sangeet Night", isCompleted = false, priority = "Medium", category = "Ceremonies"),
                ChecklistEntity(title = "Book Honeymoon Package", isCompleted = false, priority = "Low", category = "Honeymoon"),
                ChecklistEntity(title = "Send Wedding Invitations", isCompleted = false, priority = "High", category = "Invitations"),
                ChecklistEntity(title = "Book Wedding Decorator", isCompleted = false, priority = "Medium", category = "Decoration"),
                ChecklistEntity(title = "Arrange Transportation", isCompleted = false, priority = "Medium", category = "Logistics"),
                ChecklistEntity(title = "Finalize Wedding Outfits", isCompleted = false, priority = "High", category = "Attire")
            )
            
            sampleTasks.forEach { task ->
                repository.insertChecklistItem(task)
            }
        }
    }
    
    fun addChecklistItem(title: String, priority: String = "Medium", category: String = "") {
        viewModelScope.launch {
            try {
                // Check if task with same title already exists
                val existingItems = checklistItems.value ?: emptyList()
                val duplicateExists = existingItems.any { it.title.equals(title, ignoreCase = true) }
                
                if (duplicateExists) {
                    _error.value = "Task with this name already exists"
                    return@launch
                }
                
                val newItem = ChecklistEntity(
                    title = title,
                    isCompleted = false,
                    priority = priority,
                    category = category
                )
                repository.insertChecklistItem(newItem)
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }
    
    fun toggleChecklistItem(item: ChecklistEntity) {
        val updatedItem = item.copy(isCompleted = !item.isCompleted)
        updateChecklistItem(updatedItem)
    }
    
    fun updateChecklistItem(item: ChecklistEntity) {
        viewModelScope.launch {
            try {
                repository.updateChecklistItem(item)
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }
    
    fun deleteChecklistItem(item: ChecklistEntity) {
        viewModelScope.launch {
            try {
                repository.deleteChecklistItem(item)
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }
}
