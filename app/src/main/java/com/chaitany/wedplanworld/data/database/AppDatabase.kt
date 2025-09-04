package com.chaitany.wedplanworld.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.chaitany.wedplanworld.data.dao.ChecklistDao
import com.chaitany.wedplanworld.data.dao.GuestDao
import com.chaitany.wedplanworld.data.dao.VenueDao
import com.chaitany.wedplanworld.data.dao.PhotoDao
import com.chaitany.wedplanworld.data.entities.ChecklistEntity
import com.chaitany.wedplanworld.data.entities.GuestEntity
import com.chaitany.wedplanworld.data.entities.VenueEntity
import com.chaitany.wedplanworld.data.entities.PhotoEntity

@Database(
    entities = [ChecklistEntity::class, GuestEntity::class, VenueEntity::class, PhotoEntity::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun checklistDao(): ChecklistDao
    abstract fun guestDao(): GuestDao
    abstract fun venueDao(): VenueDao
    abstract fun photoDao(): PhotoDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "wedplan_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
