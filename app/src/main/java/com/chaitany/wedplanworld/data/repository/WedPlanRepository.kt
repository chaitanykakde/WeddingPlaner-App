package com.chaitany.wedplanworld.data.repository

import androidx.lifecycle.LiveData
import com.chaitany.wedplanworld.data.dao.ChecklistDao
import com.chaitany.wedplanworld.data.dao.GuestDao
import com.chaitany.wedplanworld.data.dao.VenueDao
import com.chaitany.wedplanworld.data.entities.ChecklistEntity
import com.chaitany.wedplanworld.data.entities.GuestEntity
import com.chaitany.wedplanworld.data.entities.VenueEntity

class WedPlanRepository(
    private val checklistDao: ChecklistDao,
    private val venueDao: VenueDao,
    private val guestDao: GuestDao
) {
    
    // Checklist operations
    fun getAllChecklistItems(): LiveData<List<ChecklistEntity>> = checklistDao.getAllItems()
    
    suspend fun insertChecklistItem(item: ChecklistEntity) = checklistDao.insertItem(item)
    
    suspend fun updateChecklistItem(item: ChecklistEntity) = checklistDao.updateItem(item)
    
    suspend fun deleteChecklistItem(item: ChecklistEntity) = checklistDao.deleteItem(item)
    
    suspend fun getChecklistItemCount() = checklistDao.getItemCount()
    
    // Guest operations
    fun getAllGuests(): LiveData<List<GuestEntity>> = guestDao.getAllGuests()
    
    suspend fun insertGuest(guest: GuestEntity) = guestDao.insertGuest(guest)
    
    suspend fun updateGuest(guest: GuestEntity) = guestDao.updateGuest(guest)
    
    suspend fun deleteGuest(guest: GuestEntity) = guestDao.deleteGuest(guest)
    
    suspend fun getGuestCount() = guestDao.getGuestCount()
    
    suspend fun getGuestCountByStatus(status: String) = guestDao.getGuestCountByStatus(status)
    
    // Venue operations
    fun getAllVenues(): LiveData<List<VenueEntity>> = venueDao.getAllVenues()
    
    suspend fun insertVenue(venue: VenueEntity) = venueDao.insertVenue(venue)
    
    suspend fun insertAllVenues(venues: List<VenueEntity>) = venueDao.insertAllVenues(venues)
    
    suspend fun getVenueCount() = venueDao.getVenueCount()
    
    fun getFilteredVenues(minCapacity: Int, minBudget: Int, maxBudget: Int): LiveData<List<VenueEntity>> =
        venueDao.getFilteredVenues(minCapacity, minBudget, maxBudget)
    
    suspend fun getAllVenuesSync(): List<VenueEntity> = venueDao.getAllVenuesSync()
    
    suspend fun clearAllVenues() = venueDao.clearAllVenues()
}
