package com.chaitany.wedplanworld.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.chaitany.wedplanworld.data.entities.ChecklistEntity

@Dao
interface ChecklistDao {
    
    @Query("SELECT * FROM checklist_items ORDER BY isCompleted ASC, createdAt DESC")
    fun getAllItems(): LiveData<List<ChecklistEntity>>
    
    @Insert
    suspend fun insertItem(item: ChecklistEntity): Long
    
    @Update
    suspend fun updateItem(item: ChecklistEntity)
    
    @Delete
    suspend fun deleteItem(item: ChecklistEntity)
    
    @Query("DELETE FROM checklist_items WHERE id = :itemId")
    suspend fun deleteItemById(itemId: Long)
    
    @Query("SELECT COUNT(*) FROM checklist_items")
    suspend fun getItemCount(): Int
    
    @Query("SELECT * FROM checklist_items ORDER BY isCompleted ASC, createdAt DESC")
    suspend fun getAllChecklistItemsSync(): List<ChecklistEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChecklistItem(item: ChecklistEntity): Long
}
