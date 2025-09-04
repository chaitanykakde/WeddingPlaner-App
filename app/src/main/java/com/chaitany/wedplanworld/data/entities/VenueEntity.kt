package com.chaitany.wedplanworld.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "venues")
data class VenueEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val location: String,
    val capacity: Int,
    val priceRange: String,
    val minPrice: Int,
    val maxPrice: Int,
    val imageUrl: String = "",
    val rating: Float = 0f,
    val description: String = "",
    val amenities: List<String> = emptyList(),
    val contactInfo: String = ""
)
