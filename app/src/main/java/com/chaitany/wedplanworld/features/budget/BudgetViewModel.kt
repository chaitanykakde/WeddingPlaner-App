package com.chaitany.wedplanworld.features.budget

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class BudgetViewModel(application: Application) : AndroidViewModel(application) {
    
    private val _totalBudget = MutableLiveData<Double>()
    val totalBudget: LiveData<Double> = _totalBudget
    
    private val _budgetBreakdown = MutableLiveData<List<BudgetCategory>>()
    val budgetBreakdown: LiveData<List<BudgetCategory>> = _budgetBreakdown
    
    private val _budgetItems = MutableLiveData<List<BudgetItem>>()
    val budgetItems: LiveData<List<BudgetItem>> = _budgetItems
    
    private val _spentAmount = MutableLiveData<Double>()
    val spentAmount: LiveData<Double> = _spentAmount
    
    private val _remainingAmount = MutableLiveData<Double>()
    val remainingAmount: LiveData<Double> = _remainingAmount
    
    private val sharedPrefs = application.getSharedPreferences("WedPlanBudget", 0)
    
    init {
        loadBudgetData()
    }
    
    fun loadBudgetData() {
        viewModelScope.launch {
            // Load saved budget or set default
            val savedBudget = sharedPrefs.getFloat("total_budget", 500000f).toDouble()
            _totalBudget.value = savedBudget
            
            // Load default budget breakdown
            val defaultCategories = listOf(
                BudgetCategory("Venue", 40f, savedBudget * 0.40),
                BudgetCategory("Catering", 30f, savedBudget * 0.30),
                BudgetCategory("Photography", 15f, savedBudget * 0.15),
                BudgetCategory("Decorations", 10f, savedBudget * 0.10),
                BudgetCategory("Other", 5f, savedBudget * 0.05)
            )
            _budgetBreakdown.value = defaultCategories
            
            // Load budget items
            loadBudgetItems()
            calculateTotals()
        }
    }
    
    private fun loadBudgetItems() {
        val defaultItems = listOf(
            BudgetItem("Wedding Venue Booking", "Venue", 200000.0, 180000.0),
            BudgetItem("Catering Services", "Catering", 150000.0, 145000.0),
            BudgetItem("Wedding Photography", "Photography", 75000.0, 70000.0),
            BudgetItem("Decoration & Flowers", "Decorations", 50000.0, 45000.0),
            BudgetItem("Wedding Outfits", "Other", 25000.0, 22000.0)
        )
        _budgetItems.value = defaultItems
    }
    
    private fun calculateTotals() {
        val items = _budgetItems.value ?: emptyList()
        val spent = items.sumOf { it.actualCost }
        val total = _totalBudget.value ?: 0.0
        
        _spentAmount.value = spent
        _remainingAmount.value = total - spent
    }
    
    fun updateTotalBudget(budget: Double) {
        _totalBudget.value = budget
        sharedPrefs.edit().putFloat("total_budget", budget.toFloat()).apply()
        
        // Update category allocations
        val categories = _budgetBreakdown.value?.map { category ->
            category.copy(allocatedAmount = budget * (category.percentage / 100))
        } ?: emptyList()
        _budgetBreakdown.value = categories
        
        calculateTotals()
    }
    
    fun addBudgetItem(name: String, category: String, budgetedCost: Double, actualCost: Double = 0.0) {
        val currentItems = _budgetItems.value?.toMutableList() ?: mutableListOf()
        currentItems.add(BudgetItem(name, category, budgetedCost, actualCost))
        _budgetItems.value = currentItems
        calculateTotals()
    }
    
    fun updateBudgetItem(item: BudgetItem) {
        val currentItems = _budgetItems.value?.toMutableList() ?: mutableListOf()
        val index = currentItems.indexOfFirst { it.name == item.name }
        if (index != -1) {
            currentItems[index] = item
            _budgetItems.value = currentItems
            calculateTotals()
        }
    }
}

data class BudgetCategory(
    val name: String,
    val percentage: Float,
    val allocatedAmount: Double = 0.0
)

data class BudgetItem(
    val name: String,
    val category: String,
    val budgetedCost: Double,
    val actualCost: Double
)
