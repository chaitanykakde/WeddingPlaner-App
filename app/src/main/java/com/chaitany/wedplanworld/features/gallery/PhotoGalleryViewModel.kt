package com.chaitany.wedplanworld.features.gallery

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.chaitany.wedplanworld.data.database.AppDatabase
import com.chaitany.wedplanworld.data.entities.PhotoEntity
import kotlinx.coroutines.launch

class PhotoGalleryViewModel(application: Application) : AndroidViewModel(application) {
    
    private val photoDao = com.chaitany.wedplanworld.data.database.AppDatabase.getDatabase(application).photoDao()
    
    val photos: LiveData<List<PhotoEntity>> = photoDao.getAllPhotos()
    
    private val _selectedPhoto = MutableLiveData<PhotoEntity?>()
    val selectedPhoto: LiveData<PhotoEntity?> = _selectedPhoto
    
    private val _filteredPhotos = MutableLiveData<List<PhotoEntity>>()
    val filteredPhotos: LiveData<List<PhotoEntity>> = _filteredPhotos
    
    fun addPhoto(uri: String, title: String, description: String = "", category: String = "General") {
        viewModelScope.launch {
            val photo = PhotoEntity(
                uri = uri,
                title = title,
                description = description,
                category = category
            )
            photoDao.insertPhoto(photo)
        }
    }
    
    fun updatePhoto(photo: PhotoEntity) {
        viewModelScope.launch {
            photoDao.updatePhoto(photo)
        }
    }
    
    fun deletePhoto(photoId: Int) {
        viewModelScope.launch {
            photoDao.deletePhotoById(photoId)
        }
    }
    
    fun toggleFavorite(photoId: Int, isFavorite: Boolean) {
        viewModelScope.launch {
            photoDao.updateFavoriteStatus(photoId, isFavorite)
        }
    }
    
    fun selectPhoto(photo: PhotoEntity) {
        _selectedPhoto.value = photo
    }
    
    fun clearSelectedPhoto() {
        _selectedPhoto.value = null
    }
    
    fun getPhotosByCategory(category: String): LiveData<List<PhotoEntity>> {
        return photoDao.getPhotosByCategory(category)
    }
    
    fun getFavoritePhotos(): LiveData<List<PhotoEntity>> {
        return photoDao.getFavoritePhotos()
    }
    
    fun searchPhotos(query: String): LiveData<List<PhotoEntity>> {
        return photoDao.searchPhotos(query)
    }
    
    fun getAllCategories(): LiveData<List<String>> {
        return photoDao.getAllCategories()
    }
}
