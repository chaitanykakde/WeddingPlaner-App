package com.chaitany.wedplanworld.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.chaitany.wedplanworld.data.entities.VenueEntity

@Dao
interface VenueDao {
    
    @Query("SELECT * FROM venues ORDER BY name ASC")
    fun getAllVenues(): LiveData<List<VenueEntity>>
    
    @Insert
    suspend fun insertVenue(venue: VenueEntity): Long
    
    @Insert
    suspend fun insertAllVenues(venues: List<VenueEntity>)
    
    @Update
    suspend fun updateVenue(venue: VenueEntity)
    
    @Delete
    suspend fun deleteVenue(venue: VenueEntity)
    
    @Query("SELECT COUNT(*) FROM venues")
    suspend fun getVenueCount(): Int
    
    @Query("SELECT * FROM venues ORDER BY name ASC")
    suspend fun getAllVenuesSync(): List<VenueEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVenueBackup(venue: VenueEntity): Long
    
    @Query("SELECT * FROM venues WHERE capacity >= :minCapacity AND minPrice <= :maxBudget AND maxPrice >= :minBudget")
    fun getFilteredVenues(minCapacity: Int, minBudget: Int, maxBudget: Int): LiveData<List<VenueEntity>>
    
    @Query("DELETE FROM venues")
    suspend fun clearAllVenues()
}
