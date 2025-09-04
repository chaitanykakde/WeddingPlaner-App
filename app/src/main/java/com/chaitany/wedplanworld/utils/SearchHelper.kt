package com.chaitany.wedplanworld.utils

import com.chaitany.wedplanworld.data.entities.ChecklistEntity
import com.chaitany.wedplanworld.data.entities.GuestEntity
import com.chaitany.wedplanworld.data.entities.VenueEntity

object SearchHelper {
    
    fun searchChecklistItems(items: List<ChecklistEntity>, query: String): List<ChecklistEntity> {
        if (query.isBlank()) return items
        
        val searchQuery = query.lowercase().trim()
        return items.filter { item ->
            item.title.lowercase().contains(searchQuery) ||
            item.category.lowercase().contains(searchQuery) ||
            item.priority.lowercase().contains(searchQuery)
        }
    }
    
    fun searchGuests(guests: List<GuestEntity>, query: String): List<GuestEntity> {
        if (query.isBlank()) return guests
        
        val searchQuery = query.lowercase().trim()
        return guests.filter { guest ->
            guest.name.lowercase().contains(searchQuery) ||
            guest.email.lowercase().contains(searchQuery) ||
            guest.phone.contains(searchQuery) ||
            guest.rsvpStatus.lowercase().contains(searchQuery) ||
            guest.category.lowercase().contains(searchQuery)
        }
    }
    
    fun searchVenues(venues: List<VenueEntity>, query: String): List<VenueEntity> {
        if (query.isBlank()) return venues
        
        val searchQuery = query.lowercase().trim()
        return venues.filter { venue ->
            venue.name.lowercase().contains(searchQuery) ||
            venue.location.lowercase().contains(searchQuery) ||
            venue.description.lowercase().contains(searchQuery) ||
            venue.amenities.any { it.lowercase().contains(searchQuery) } ||
            venue.priceRange.lowercase().contains(searchQuery)
        }
    }
    
    fun filterChecklistByPriority(items: List<ChecklistEntity>, priority: String): List<ChecklistEntity> {
        return if (priority == "All") items else items.filter { it.priority == priority }
    }
    
    fun filterChecklistByStatus(items: List<ChecklistEntity>, completed: Boolean?): List<ChecklistEntity> {
        return when (completed) {
            null -> items
            true -> items.filter { it.isCompleted }
            false -> items.filter { !it.isCompleted }
        }
    }
    
    fun filterGuestsByStatus(guests: List<GuestEntity>, status: String): List<GuestEntity> {
        return if (status == "All") guests else guests.filter { it.rsvpStatus == status }
    }
    
    fun filterGuestsByCategory(guests: List<GuestEntity>, category: String): List<GuestEntity> {
        return if (category == "All") guests else guests.filter { it.category == category }
    }
}
