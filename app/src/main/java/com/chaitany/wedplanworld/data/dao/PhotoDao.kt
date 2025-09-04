package com.chaitany.wedplanworld.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.chaitany.wedplanworld.data.entities.PhotoEntity

@Dao
interface PhotoDao {
    
    @Query("SELECT * FROM photos ORDER BY createdAt DESC")
    fun getAllPhotos(): LiveData<List<PhotoEntity>>
    
    @Query("SELECT * FROM photos WHERE category = :category ORDER BY createdAt DESC")
    fun getPhotosByCategory(category: String): LiveData<List<PhotoEntity>>
    
    @Query("SELECT * FROM photos WHERE isFavorite = 1 ORDER BY createdAt DESC")
    fun getFavoritePhotos(): LiveData<List<PhotoEntity>>
    
    @Query("SELECT * FROM photos WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' ORDER BY createdAt DESC")
    fun searchPhotos(query: String): LiveData<List<PhotoEntity>>
    
    @Query("SELECT DISTINCT category FROM photos ORDER BY category")
    fun getAllCategories(): LiveData<List<String>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(photo: PhotoEntity): Long
    
    @Update
    suspend fun updatePhoto(photo: PhotoEntity)
    
    @Delete
    suspend fun deletePhoto(photo: PhotoEntity)
    
    @Query("DELETE FROM photos WHERE id = :photoId")
    suspend fun deletePhotoById(photoId: Int)
    
    @Query("UPDATE photos SET isFavorite = :isFavorite WHERE id = :photoId")
    suspend fun updateFavoriteStatus(photoId: Int, isFavorite: Boolean)
    
    @Query("SELECT * FROM photos ORDER BY createdAt DESC")
    suspend fun getAllPhotosSync(): List<PhotoEntity>
}
