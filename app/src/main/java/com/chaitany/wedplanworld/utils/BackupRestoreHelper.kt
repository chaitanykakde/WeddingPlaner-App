package com.chaitany.wedplanworld.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.chaitany.wedplanworld.data.database.AppDatabase
import com.chaitany.wedplanworld.data.entities.*
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileReader
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

object BackupRestoreHelper {
    
    data class WeddingBackupData(
        val backupDate: String,
        val appVersion: String = "1.0",
        val weddingDate: Long,
        val checklistItems: List<ChecklistEntity>,
        val guests: List<GuestEntity>,
        val venues: List<VenueEntity>,
        val photos: List<PhotoEntity>,
        val preferences: Map<String, Any>
    )
    
    suspend fun createBackup(context: Context): Intent? = withContext(Dispatchers.IO) {
        try {
            val database = AppDatabase.getDatabase(context)
            val sharedPrefs = context.getSharedPreferences("wedding_prefs", Context.MODE_PRIVATE)
            
            // Collect all data
            val checklistItems = database.checklistDao().getAllChecklistItemsSync()
            val guests = database.guestDao().getAllGuestsSync()
            val venues = database.venueDao().getAllVenuesSync()
            val photos = database.photoDao().getAllPhotosSync()
            
            // Get preferences
            val preferences = mutableMapOf<String, Any>()
            sharedPrefs.all.forEach { (key, value) ->
                value?.let { preferences[key] = it }
            }
            
            val backupData = WeddingBackupData(
                backupDate = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()),
                weddingDate = sharedPrefs.getLong("wedding_date", 0L),
                checklistItems = checklistItems,
                guests = guests,
                venues = venues,
                photos = photos,
                preferences = preferences
            )
            
            val gson = GsonBuilder().setPrettyPrinting().create()
            val jsonString = gson.toJson(backupData)
            
            val fileName = "WedPlan_Backup_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.json"
            val file = File(context.getExternalFilesDir(null), fileName)
            
            FileWriter(file).use { writer ->
                writer.write(jsonString)
            }
            
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            
            Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "WedPlan Backup")
                putExtra(Intent.EXTRA_TEXT, "Complete backup of your wedding planning data.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    suspend fun restoreFromBackup(context: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val database = AppDatabase.getDatabase(context)
            val sharedPrefs = context.getSharedPreferences("wedding_prefs", Context.MODE_PRIVATE)
            
            val inputStream = context.contentResolver.openInputStream(uri)
            val jsonString = inputStream?.bufferedReader()?.use { it.readText() }
            
            if (jsonString != null) {
                val gson = Gson()
                val backupData = gson.fromJson(jsonString, WeddingBackupData::class.java)
                
                // Clear existing data
                database.clearAllTables()
                
                // Restore data
                backupData.checklistItems.forEach { item ->
                    database.checklistDao().insertChecklistItem(item.copy(id = 0))
                }
                
                backupData.guests.forEach { guest ->
                    database.guestDao().insertGuestBackup(guest.copy(id = 0))
                }
                
                backupData.venues.forEach { venue ->
                    database.venueDao().insertVenueBackup(venue.copy(id = 0))
                }
                
                backupData.photos.forEach { photo ->
                    database.photoDao().insertPhoto(photo.copy(id = 0))
                }
                
                // Restore preferences
                val editor = sharedPrefs.edit()
                backupData.preferences.forEach { (key, value) ->
                    when (value) {
                        is String -> editor.putString(key, value)
                        is Int -> editor.putInt(key, value)
                        is Long -> editor.putLong(key, value)
                        is Float -> editor.putFloat(key, value)
                        is Boolean -> editor.putBoolean(key, value)
                    }
                }
                editor.apply()
                
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    fun validateBackupFile(context: Context, uri: Uri): Boolean {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val jsonString = inputStream?.bufferedReader()?.use { it.readText() }
            
            if (jsonString != null) {
                val gson = Gson()
                val backupData = gson.fromJson(jsonString, WeddingBackupData::class.java)
                backupData.appVersion.isNotEmpty()
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }
}
