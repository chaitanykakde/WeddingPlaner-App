package com.chaitany.wedplanworld.features.venues

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.chaitany.wedplanworld.data.database.AppDatabase
import com.chaitany.wedplanworld.data.entities.VenueEntity
import com.chaitany.wedplanworld.data.repository.WedPlanRepository
import kotlinx.coroutines.launch

class VenuesViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: WedPlanRepository
    
    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading
    
    private val _filteredVenues = MutableLiveData<List<VenueEntity>>()
    val filteredVenues: LiveData<List<VenueEntity>> = _filteredVenues
    
    val venues: LiveData<List<VenueEntity>>
    private var allVenues: List<VenueEntity> = emptyList()
    private var currentBudgetFilter: Pair<Int, Int>? = null
    private var currentCapacityFilter: Int? = null
    
    init {
        val database = AppDatabase.getDatabase(application)
        repository = WedPlanRepository(
            database.checklistDao(),
            database.venueDao(),
            database.guestDao()
        )
        venues = repository.getAllVenues()
        
        // Initialize filteredVenues with all venues initially
        _filteredVenues.value = emptyList()
        
        // Initialize with sample data if empty
        viewModelScope.launch {
            val count = repository.getVenueCount()
            if (count == 0) {
                createSampleVenues()
            }
        }
    }
    
    fun loadSampleVenues() {
        viewModelScope.launch {
            // Always recreate venues to ensure fresh data with correct image URLs
            createSampleVenues()
        }
    }
    
    fun filterByBudget(minBudget: Int, maxBudget: Int) {
        currentBudgetFilter = Pair(minBudget, maxBudget)
        applyFilters()
    }
    
    fun filterByCapacity(capacity: Int) {
        currentCapacityFilter = capacity
        applyFilters()
    }
    
    fun clearFilters() {
        currentBudgetFilter = null
        currentCapacityFilter = null
        _filteredVenues.value = allVenues
    }
    
    private fun applyFilters() {
        var filtered = allVenues
        
        currentBudgetFilter?.let { (min, max) ->
            filtered = filtered.filter { venue ->
                venue.minPrice >= min && venue.maxPrice <= max
            }
        }
        
        currentCapacityFilter?.let { capacity ->
            filtered = filtered.filter { venue ->
                venue.capacity >= capacity
            }
        }
        
        _filteredVenues.value = filtered
    }
    
    fun updateVenuesList(venues: List<VenueEntity>) {
        allVenues = venues
        if (currentBudgetFilter == null && currentCapacityFilter == null) {
            _filteredVenues.value = venues
        } else {
            applyFilters()
        }
    }
    
    private fun createSampleVenues() {
        viewModelScope.launch {
            // Clear existing venues first to avoid old data
            repository.clearAllVenues()
            
            val venues = listOf(
                VenueEntity(
                    name = "Royal Palace Gardens",
                    location = "Mumbai, Maharashtra",
                    priceRange = "₹2,50,000",
                    minPrice = 250000,
                    maxPrice = 250000,
                    capacity = 500,
                    description = "Luxurious palace venue with beautiful gardens and royal architecture. Perfect for grand wedding celebrations with traditional charm.",
                    amenities = listOf("AC Halls", "Parking", "Catering", "Decoration", "Bridal Suite", "Garden Area"),
                    rating = 4.8f,
                    imageUrl = "v1.jpeg"
                ),
                VenueEntity(
                    name = "Garden Paradise Resort",
                    location = "Gurgaon",
                    priceRange = "₹1,50,000",
                    minPrice = 150000,
                    maxPrice = 150000,
                    capacity = 300,
                    description = "Beautiful outdoor wedding venue with lush gardens and scenic views. Perfect for nature lovers.",
                    amenities = listOf("Garden Setting", "Parking", "Catering", "Photography", "Outdoor Lighting"),
                    rating = 4.6f,
                    imageUrl = "v2.jpeg",
                ),
                VenueEntity(
                    name = "Heritage Haveli",
                    location = "Old Delhi",
                    priceRange = "₹3,00,000",
                    minPrice = 300000,
                    maxPrice = 300000,
                    capacity = 400,
                    description = "Traditional haveli with authentic Rajasthani architecture and royal heritage.",
                    amenities = listOf("Heritage Architecture", "Traditional Decor", "Catering", "Cultural Programs", "Parking"),
                    rating = 4.9f,
                    imageUrl = "v3.jpeg",
                ),
                VenueEntity(
                    name = "Lakeside Manor",
                    location = "Noida",
                    priceRange = "₹2,00,000",
                    minPrice = 200000,
                    maxPrice = 200000,
                    capacity = 350,
                    description = "Elegant lakeside venue offering stunning water views and modern amenities.",
                    amenities = listOf("Lake View", "Modern Facilities", "Catering", "Boat Rides", "Parking", "Bridal Suite"),
                    rating = 4.7f,
                    imageUrl = "v4.jpeg",
                ),
                VenueEntity(
                    name = "Crystal Ballroom",
                    location = "South Delhi",
                    priceRange = "₹4,00,000",
                    minPrice = 400000,
                    maxPrice = 400000,
                    capacity = 600,
                    description = "Ultra-luxurious ballroom with crystal fixtures and premium services.",
                    amenities = listOf("Crystal Chandeliers", "Premium Catering", "Valet Parking", "Concierge Service", "Bridal Lounge"),
                    rating = 4.9f,
                    imageUrl = "v5.jpeg",
                )
            )
            
            // Save venues to database
            venues.forEach { venue ->
                repository.insertVenue(venue)
            }
            
            _filteredVenues.value = venues
            allVenues = venues
        }
    }
}
