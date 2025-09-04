package com.chaitany.wedplanworld.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "photos")
data class PhotoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val uri: String,
    val title: String,
    val description: String = "",
    val category: String = "General", // Wedding, Venue, Dress, Flowers, etc.
    val createdAt: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false
) : Serializable
