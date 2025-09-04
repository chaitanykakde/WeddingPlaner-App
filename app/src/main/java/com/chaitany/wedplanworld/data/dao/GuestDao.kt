package com.chaitany.wedplanworld.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.chaitany.wedplanworld.data.entities.GuestEntity

@Dao
interface GuestDao {
    
    @Query("SELECT * FROM guests ORDER BY name ASC")
    fun getAllGuests(): LiveData<List<GuestEntity>>
    
    @Insert
    suspend fun insertGuest(guest: GuestEntity): Long
    
    @Update
    suspend fun updateGuest(guest: GuestEntity)
    
    @Delete
    suspend fun deleteGuest(guest: GuestEntity)
    
    @Query("DELETE FROM guests WHERE id = :guestId")
    suspend fun deleteGuestById(guestId: Long)
    
    @Query("SELECT COUNT(*) FROM guests")
    suspend fun getGuestCount(): Int
    
    @Query("SELECT COUNT(*) FROM guests WHERE rsvpStatus = :status")
    suspend fun getGuestCountByStatus(status: String): Int
    
    @Query("SELECT * FROM guests ORDER BY name ASC")
    suspend fun getAllGuestsSync(): List<GuestEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuestBackup(guest: GuestEntity): Long
}
