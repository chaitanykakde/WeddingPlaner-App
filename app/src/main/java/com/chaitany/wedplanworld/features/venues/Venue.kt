package com.chaitany.wedplanworld.features.venues

data class Venue(
    val id: String = "",
    val name: String = "",
    val location: String = "",
    val capacity: Int = 0,
    val priceRange: String = "",
    val minPrice: Int = 0,
    val maxPrice: Int = 0,
    val imageUrl: String = "",
    val rating: Float = 0f,
    val description: String = "",
    val amenities: List<String> = emptyList(),
    val contactInfo: String = ""
)
